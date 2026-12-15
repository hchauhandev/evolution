'use strict';

// A page opened straight from disk cannot write files.
// This small server is what lets a click on the page be saved into tracker.json.
// It has no dependencies, answers only on this computer, and serves only the tracker.

const http = require('node:http');
const fs = require('node:fs');
const path = require('node:path');
const { exec } = require('node:child_process');

const { InvalidTrackerError, UnknownUnitError, setUnitDone, validateTracker } = require('./tracker-store');

const PORT = Number(process.env.TRACKER_PORT) || 4310;
const HOST = '127.0.0.1';
const ADDRESS = `http://localhost:${PORT}`;
const DATA_FILE = path.join(__dirname, 'tracker.json');
const PAGE_FILE = path.join(__dirname, 'index.html');
const MAX_BODY_BYTES = 1024;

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
      if (size > MAX_BODY_BYTES) {
        reject(new RangeError('The request is too large.'));
        request.destroy();
        return;
      }
      parts.push(part);
    });
    request.on('end', () => resolve(Buffer.concat(parts).toString('utf8')));
    request.on('error', reject);
  });
}

async function updateUnit(request, response, unitId) {
  // A JSON content type and a matching origin together keep other websites from ticking units.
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
    return sendJson(response, 400, { error: 'The change could not be read.' });
  }
  if (change === null || typeof change.done !== 'boolean') {
    return sendJson(response, 400, { error: 'The change needs "done" set to true or false.' });
  }

  const updated = setUnitDone(readTracker(), unitId, change.done, new Date());
  writeTracker(updated);
  return sendJson(response, 200, updated);
}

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
  const unitRoute = /^\/api\/units\/([A-Za-z0-9-]+)$/.exec(pathname);
  if (request.method === 'POST' && unitRoute) {
    return updateUnit(request, response, unitRoute[1]);
  }
  return sendJson(response, 404, { error: 'Nothing is served at this address.' });
}

function handle(request, response) {
  route(request, response).catch((error) => {
    if (error instanceof UnknownUnitError) {
      return sendJson(response, 404, { error: error.message });
    }
    if (error instanceof InvalidTrackerError || error instanceof SyntaxError) {
      return sendJson(response, 500, { error: `tracker.json could not be used: ${error.message}` });
    }
    console.error(error);
    return sendJson(response, 500, { error: 'The tracker hit an unexpected problem. See the terminal window.' });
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
