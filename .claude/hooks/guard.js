#!/usr/bin/env node
'use strict';

// Entry point of the guard hook.
// The app runs this before an AI tool call and passes the call as JSON on standard input.
//
// Why this file is separate from guard-rules.js:
// reading input and files can fail in many ways, and every failure must end in a refusal.
// Keeping that here leaves the rules a pure function that is easy to test.

const fs = require('node:fs');
const path = require('node:path');

// The exit code that tells the app to block the tool call.
// Any other non-zero code would let the call through, which is why every error path ends here.
const REFUSE = 2;

const VERIFIER_AGENT = 'chunk-verifier';

// Files only the developer may change. An entry ending in "/" covers a whole folder.
const OWN_PATHS = Object.freeze([
  'docs/workflow/reserved-files.txt',
  'docs/workflow/verifier-commands.txt',
  '.claude/settings.json',
  '.claude/hooks/',
  '.claude/agents/chunk-verifier.md',
]);

function refuse(message) {
  process.stderr.write(`Guard: ${message}\n`);
  process.exit(REFUSE);
}

// Returns the non-empty, non-comment lines of a list file, or null when it cannot be read.
// null is kept distinct from an empty list: "nothing reserved" is fine, "cannot tell" is not.
function readList(file) {
  let text;
  try {
    text = fs.readFileSync(file, 'utf8');
  } catch {
    return null;
  }
  return text
    .split(/\r?\n/)
    .map((line) => line.trim())
    .filter((line) => line.length > 0 && !line.startsWith('#'));
}

function main() {
  let input = null;
  let inputError = null;
  try {
    input = JSON.parse(fs.readFileSync(0, 'utf8'));
  } catch (error) {
    inputError = error;
  }

  const projectDir = process.env.CLAUDE_PROJECT_DIR || (input && input.cwd);
  if (!projectDir) {
    refuse('cannot tell which project this is, so the action is blocked.');
  }

  // A project without a profile does not use the workflow, so the guard stays out of its way.
  const workflowDir = path.join(projectDir, 'docs', 'workflow');
  if (!fs.existsSync(path.join(workflowDir, 'profile.md'))) {
    process.exit(0);
  }

  if (inputError) {
    refuse(`could not read the tool call (${inputError.message}), so the action is blocked.`);
  }

  const { decide } = require('./guard-rules.js');
  const result = decide(input, {
    projectDir,
    platform: process.platform,
    reserved: readList(path.join(workflowDir, 'reserved-files.txt')),
    verifierCommands: readList(path.join(workflowDir, 'verifier-commands.txt')),
    ownPaths: OWN_PATHS,
    verifierAgent: VERIFIER_AGENT,
  });

  if (result && result.allow === true) {
    process.exit(0);
  }
  refuse(result && result.reason ? result.reason : 'the rules gave no clear answer, so the action is blocked.');
}

try {
  main();
} catch (error) {
  refuse(`the guard itself failed (${error.message}). The developer needs to fix .claude/hooks.`);
}
