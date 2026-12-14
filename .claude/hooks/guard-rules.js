'use strict';

// The guard's decision, as one pure function.
// It reads no files and no environment: everything it needs arrives as arguments.
// That keeps every rule testable; guard-rules.test.js is the contract.

const path = require('node:path');

const EDIT_TOOLS = new Set(['Edit', 'Write', 'MultiEdit', 'NotebookEdit']);
const SHELL_TOOLS = new Set(['Bash', 'PowerShell', 'Monitor']);

// A read-only git command made of plain arguments only.
// The character set leaves out everything a shell could use to chain or redirect:
// ; & | > < $ ( ) ` and quotes. Anything outside the set fails the whole match.
const READ_ONLY_GIT = /^git (status|diff|log|show)( [A-Za-z0-9._\/~^:=-]+)*$/;

// The one option of those git commands that writes a file.
const GIT_WRITES_A_FILE = /(^| )--output/;

const ALLOW = Object.freeze({ allow: true });

function refuse(reason) {
  return { allow: false, reason };
}

// Puts a path or command into the form the lists use, so the two can be compared.
// Windows treats "Billing.js" and "BILLING.JS" as one file, so case is dropped there and only there.
function comparable(text, isWindows) {
  const forwardSlashes = text.replace(/\\/g, '/');
  return isWindows ? forwardSlashes.toLowerCase() : forwardSlashes;
}

// Where the target sits inside the project, or null when it is outside.
// The platform's own path rules are chosen from the config, not from the machine running
// this code, so Windows paths are judged correctly in a test run on any system.
// Resolving first means a path with ".." is judged by where it really points.
function pathInsideProject(target, config, isWindows) {
  const paths = isWindows ? path.win32 : path.posix;
  const absolute = paths.resolve(config.projectDir, target);
  const relative = paths.relative(config.projectDir, absolute);
  const isOutside = relative === '' || relative.startsWith('..') || paths.isAbsolute(relative);
  return isOutside ? null : comparable(relative, isWindows);
}

// Returns the entry, as written in its list, that covers the path. null when none does.
// An entry ending in "/" covers a whole folder. Keeping the slash in the comparison is what
// stops "src/owner/" from matching "src/owner-notes/".
function entryCovering(relativePath, entries, isWindows) {
  for (const entry of entries) {
    const wanted = comparable(entry, isWindows);
    const covers = wanted.endsWith('/') ? relativePath.startsWith(wanted) : relativePath === wanted;
    if (covers) {
      return entry;
    }
  }
  return null;
}

// Inside a plugin the agent is named "<plugin>:<agent>", so both forms count.
// The colon keeps a look-alike such as "not-chunk-verifier" from qualifying.
function isVerifier(agentType, verifierAgent) {
  return (
    typeof agentType === 'string' &&
    (agentType === verifierAgent || agentType.endsWith(`:${verifierAgent}`))
  );
}

function decideEdit(toolInput, callerIsVerifier, config, isWindows) {
  if (callerIsVerifier) {
    return refuse('the verifier reports on files and never edits them.');
  }

  const target = toolInput.file_path || toolInput.notebook_path;
  if (typeof target !== 'string' || target === '') {
    return refuse('the edit call carries no file path, so it cannot be judged.');
  }

  const relativePath = pathInsideProject(target, config, isWindows);
  if (relativePath === null) {
    return ALLOW;
  }

  const ownEntry = entryCovering(relativePath, config.ownPaths, isWindows);
  if (ownEntry) {
    return refuse(`${ownEntry} belongs to the guard. Give the developer the exact text to paste.`);
  }

  const reservedEntry = entryCovering(relativePath, config.reserved, isWindows);
  if (reservedEntry) {
    return refuse(`${reservedEntry} is reserved for the developer. Help with a question or a hint, not an edit.`);
  }

  return ALLOW;
}

// The verifier is held to exact matching, which needs no parsing of the command and so
// leaves nothing to get subtly wrong.
function decideVerifierCommand(command, config) {
  const isListed = config.verifierCommands.some((listed) => listed.trim() === command);
  if (isListed) {
    return ALLOW;
  }
  if (READ_ONLY_GIT.test(command) && !GIT_WRITES_A_FILE.test(command)) {
    return ALLOW;
  }
  return refuse(
    'the verifier may run only the commands in docs/workflow/verifier-commands.txt and read-only git. ' +
      'Report the check as NOT VERIFIED and name the command you needed.'
  );
}

// For everyone else this only catches a command that names a reserved entry.
// It prevents accidents; it is not a wall, because a shell can reach a file in ways
// that never spell its path.
function decideOrdinaryCommand(command, config, isWindows) {
  const text = comparable(command, isWindows);
  for (const entry of config.reserved) {
    if (text.includes(comparable(entry, isWindows))) {
      return refuse(`the command names ${entry}, which is reserved for the developer.`);
    }
  }
  return ALLOW;
}

/**
 * Decides whether one tool call may go ahead.
 *
 * @param {object} input   the tool call, exactly as the app describes it
 * @param {object} config  what the guard knows about this project
 * @returns {{allow: true} | {allow: false, reason: string}}
 */
function decide(input, config) {
  const isEdit = EDIT_TOOLS.has(input.tool_name);
  const isShell = SHELL_TOOLS.has(input.tool_name);
  if (!isEdit && !isShell) {
    return ALLOW;
  }

  // A list that could not be read is not the same as an empty list.
  // "Cannot tell what is reserved" must block, or a broken guard would look like a working one.
  if (!Array.isArray(config.reserved)) {
    return refuse('docs/workflow/reserved-files.txt is missing or unreadable. The developer needs to restore it.');
  }
  if (!Array.isArray(config.verifierCommands)) {
    return refuse('docs/workflow/verifier-commands.txt is missing or unreadable. The developer needs to restore it.');
  }

  const isWindows = config.platform === 'win32';
  const callerIsVerifier = isVerifier(input.agent_type, config.verifierAgent);
  const toolInput = input.tool_input || {};

  if (isEdit) {
    return decideEdit(toolInput, callerIsVerifier, config, isWindows);
  }

  if (typeof toolInput.command !== 'string' || toolInput.command.trim() === '') {
    return refuse('the shell call carries no command text, so it cannot be judged.');
  }
  const command = toolInput.command.trim();

  return callerIsVerifier
    ? decideVerifierCommand(command, config)
    : decideOrdinaryCommand(command, config, isWindows);
}

module.exports = { decide };
