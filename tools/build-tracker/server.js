'use strict';

// A page opened straight from disk cannot write files.
// This small server is what lets a tick or a journal entry on the page be saved into tracker.json.
// It has no dependencies, answers only on this computer, and serves only the tracker.

const http = require('node:http');
const fs = require('node:fs');
const path = require('node:path');
const { exec } = require('node:child_process');

const {
  InvalidChangeError,
  InvalidTrackerError,
  UnknownEntryError,
  UnknownStepError,
  UnknownUnitError,
  addLogEntry,
  removeLogEntry,
  resolveLogEntry,
  setStepDone,
  setUnitDone,
  validateTracker,
} = require('./tracker-store');

const PORT = Number(process.env.TRACKER_PORT) || 4310;
const HOST = '127.0.0.1';
const ADDRESS = `http://localhost:${PORT}`;
const DATA_FILE = path.join(__dirname, 'tracker.json');
const PAGE_FILE = path.join(__dirname, 'index.html');
// Room for one journal entry of the longest allowed length, and little more.
const MAX_BODY_BYTES = 4096;

// Requests must name this server by its local address.
// Without this, another website could point its own name at 127.0.0.1 and reach the tracker.
const ALLOWED_HOSTS = new Set([`localhost:${PORT}`, `127.0.0.1:${PORT}`]);

function readTracker() {
  return validateTracker(JSON.parse(fs.readFileSync(DATA_FILE, 'utf8')));
}

function writeTracker(tracker) {
  // Write to a second file and rename it, so a crash mid-write cannot leave half a tracker behind.
  const temporaryFile = `${DATA_FILE}.tmp`;
  fs.writeFileSync(temporaryFile, `${JSON.stringify(tracker, null, 2)}\n`, 'utf8');
  fs.renameSync(temporaryFile, DATA_FILE);
}

function sendJson(response, status, body) {
  response.writeHead(status, { 'Content-Type': 'application/json; charset=utf-8', 'Cache-Control': 'no-store' });
  response.end(JSON.stringify(body));
}

function sendPage(response) {
  response.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8', 'Cache-Control': 'no-store' });
  response.end(fs.readFileSync(PAGE_FILE));
}

function readBody(request) {
  return new Promise((resolve, reject) => {
    const parts = [];
    let size = 0;
    request.on('data', (part) => {
      size += part.length;
      // Past the limit the rest is read and thrown away, so the page still gets a clear answer instead of a dropped connection.
      if (size <= MAX_BODY_BYTES) {
        parts.push(part);
      }
    });
    request.on('end', () => {
      if (size > MAX_BODY_BYTES) {
        reject(new RangeError('The request is too large.'));
      } else {
        resolve(Buffer.concat(parts).toString('utf8'));
      }
    });
    request.on('error', reject);
  });
}

function needDone(change) {
  if (typeof change.done !== 'boolean') {
    throw new InvalidChangeError('The change needs "done" set to true or false.');
  }
  return change.done;
}

/**
 * Reads one change from the page, applies it and saves the file.
 * "apply" receives the current tracker, the change and today's date, and returns the new tracker.
 */
async function saveChange(request, response, apply) {
  // A JSON content type and a matching origin together keep other websites from changing the tracker.
  const contentType = request.headers['content-type'] || '';
  const origin = request.headers.origin;
  if (!contentType.startsWith('application/json')) {
    return sendJson(response, 415, { error: 'Send the change as JSON.' });
  }
  if (origin !== undefined && origin !== `http://${request.headers.host}`) {
    return sendJson(response, 403, { error: 'Changes are accepted only from the tracker page.' });
  }

  let change;
  try {
    change = JSON.parse(await readBody(request));
  } catch (error) {
    if (error instanceof RangeError) {
      return sendJson(response, 413, { error: 'That is too long to save.' });
    }
    return sendJson(response, 400, { error: 'The change could not be read.' });
  }
  if (change === null || typeof change !== 'object') {
    return sendJson(response, 400, { error: 'The change could not be read.' });
  }

  const updated = apply(readTracker(), change, new Date());
  writeTracker(updated);
  return sendJson(response, 200, updated);
}

// Every change is a POST. The pattern names the thing being changed, and its groups are passed on as ids.
const CHANGES = [
  {
    pattern: /^\/api\/units\/([A-Za-z0-9-]+)$/,
    apply: ([unitId]) => (tracker, change, today) => setUnitDone(tracker, unitId, needDone(change), today),
  },
  {
    pattern: /^\/api\/units\/([A-Za-z0-9-]+)\/steps\/([A-Za-z0-9-]+)$/,
    apply: ([unitId, stepId]) => (tracker, change, today) => setStepDone(tracker, unitId, stepId, needDone(change), today),
  },
  {
    pattern: /^\/api\/log$/,
    apply: () => (tracker, change, today) => addLogEntry(tracker, change, today),
  },
  {
    pattern: /^\/api\/log\/([A-Za-z0-9-]+)$/,
    apply: ([entryId]) => (tracker, change, today) =>
      change.remove === true ? removeLogEntry(tracker, entryId) : resolveLogEntry(tracker, entryId, change.resolution, today),
  },
];

async function route(request, response) {
  if (!ALLOWED_HOSTS.has(request.headers.host)) {
    return sendJson(response, 403, { error: 'Open the tracker at its local address.' });
  }

  const { pathname } = new URL(request.url, ADDRESS);

  if (request.method === 'GET' && pathname === '/') {
    return sendPage(response);
  }
  if (request.method === 'GET' && pathname === '/api/tracker') {
    return sendJson(response, 200, readTracker());
  }
  if (request.method === 'POST') {
    for (const { pattern, apply } of CHANGES) {
      const match = pattern.exec(pathname);
      if (match) {
        return saveChange(request, response, apply(match.slice(1)));
      }
    }
  }
  return sendJson(response, 404, { error: 'Nothing is served at this address.' });
}

function handle(request, response) {
  route(request, response).catch((error) => {
    if (error instanceof UnknownUnitError || error instanceof UnknownStepError || error instanceof UnknownEntryError) {
      return sendJson(response, 404, { error: error.message });
    }
    if (error instanceof InvalidChangeError) {
      return sendJson(response, 400, { error: error.message });
    }
    if (error instanceof InvalidTrackerError || error instanceof SyntaxError) {
      return sendJson(response, 500, { error: `tracker.json could not be used: ${error.message}` });
    }
    console.error(error);
    return sendJson(response, 500, { error: 'The tracker hit an unexpected problem. See its window, or tracker.log when it runs with no window.' });
  });
}

function openInBrowser() {
  const command = { win32: `start "" "${ADDRESS}"`, darwin: `open "${ADDRESS}"` }[process.platform] || `xdg-open "${ADDRESS}"`;
  exec(command, (error) => {
    if (error) {
      console.log(`Open ${ADDRESS} in your browser.`);
    }
  });
}

const shouldOpen = process.argv.includes('--open');
const server = http.createServer(handle);

server.on('error', (error) => {
  if (error.code === 'EADDRINUSE') {
    // The usual cause is a tracker window that is already open, so show that one instead of failing.
    console.log(`The tracker is already running at ${ADDRESS}.`);
    if (shouldOpen) {
      openInBrowser();
    }
    return;
  }
  throw error;
});

server.listen(PORT, HOST, () => {
  console.log(`Build tracker running at ${ADDRESS}`);
  console.log('Keep this window open while you use it. Press Ctrl+C to stop.');
  if (shouldOpen) {
    openInBrowser();
  }
});
