'use strict';

// The contract for guard-rules.js.
// These tests were written before the rules, so they say what the rules must do, not what they happen to do.
// Run with:  node --test .claude/hooks/guard-rules.test.js

const test = require('node:test');
const assert = require('node:assert/strict');
const { decide } = require('./guard-rules.js');

// ---------- shared test data ----------

const WINDOWS = Object.freeze({
  projectDir: 'C:\\work\\demo',
  platform: 'win32',
  reserved: Object.freeze(['src/app/Billing.js', 'src/owner/']),
  verifierCommands: Object.freeze(['node --test tests/all.test.js']),
  ownPaths: Object.freeze([
    'docs/workflow/reserved-files.txt',
    'docs/workflow/verifier-commands.txt',
    '.claude/settings.json',
    '.claude/hooks/',
    '.claude/agents/chunk-verifier.md',
  ]),
  verifierAgent: 'chunk-verifier',
});

const LINUX = Object.freeze({ ...WINDOWS, projectDir: '/work/demo', platform: 'linux' });

function editCall(filePath, extra = {}) {
  return { tool_name: 'Edit', tool_input: { file_path: filePath }, ...extra };
}

function shellCall(command, extra = {}) {
  return { tool_name: 'Bash', tool_input: { command }, ...extra };
}

const AS_VERIFIER = Object.freeze({ agent_type: 'chunk-verifier' });

function assertAllowed(result) {
  assert.deepEqual(result, { allow: true });
}

function assertRefused(result, mustMention) {
  assert.equal(result.allow, false, 'expected the action to be refused');
  assert.equal(typeof result.reason, 'string', 'a refusal must carry a reason');
  assert.ok(result.reason.length > 0, 'the reason must not be empty');
  if (mustMention) {
    assert.ok(
      result.reason.includes(mustMention),
      `the reason should mention "${mustMention}", got: ${result.reason}`
    );
  }
}

// ---------- tools the guard does not care about ----------

test('a tool that neither edits nor runs commands is allowed', () => {
  assertAllowed(decide({ tool_name: 'Read', tool_input: { file_path: 'C:\\work\\demo\\src\\app\\Billing.js' } }, WINDOWS));
});

// ---------- edit tools: ordinary files ----------

test('editing an ordinary file is allowed', () => {
  assertAllowed(decide(editCall('C:\\work\\demo\\src\\app\\Invoice.js'), WINDOWS));
});

test('an empty reserved list allows ordinary edits', () => {
  assertAllowed(decide(editCall('C:\\work\\demo\\src\\app\\Billing.js'), { ...WINDOWS, reserved: [] }));
});

test('a file outside the project is not the guard\'s business', () => {
  assertAllowed(decide(editCall('C:\\other\\place\\src\\app\\Billing.js'), WINDOWS));
});

// ---------- edit tools: reserved files ----------

test('editing a reserved file is refused and the reason names it', () => {
  assertRefused(decide(editCall('C:\\work\\demo\\src\\app\\Billing.js'), WINDOWS), 'src/app/Billing.js');
});

test('Write is guarded the same way as Edit', () => {
  const call = { tool_name: 'Write', tool_input: { file_path: 'C:\\work\\demo\\src\\app\\Billing.js' } };
  assertRefused(decide(call, WINDOWS), 'src/app/Billing.js');
});

test('MultiEdit is guarded the same way as Edit', () => {
  const call = { tool_name: 'MultiEdit', tool_input: { file_path: 'C:\\work\\demo\\src\\app\\Billing.js' } };
  assertRefused(decide(call, WINDOWS), 'src/app/Billing.js');
});

test('NotebookEdit carries its path in notebook_path', () => {
  const call = { tool_name: 'NotebookEdit', tool_input: { notebook_path: 'C:\\work\\demo\\src\\owner\\notes.ipynb' } };
  assertRefused(decide(call, WINDOWS), 'src/owner/');
});

test('a reserved entry ending in a slash covers everything inside that folder', () => {
  assertRefused(decide(editCall('C:\\work\\demo\\src\\owner\\deep\\File.js'), WINDOWS), 'src/owner/');
});

test('a name that only starts like a reserved file is not reserved', () => {
  assertAllowed(decide(editCall('C:\\work\\demo\\src\\app\\Billing.jsx'), WINDOWS));
});

test('a folder that only starts like a reserved folder is not reserved', () => {
  assertAllowed(decide(editCall('C:\\work\\demo\\src\\owner-notes\\File.js'), WINDOWS));
});

test('on Windows, letter case does not get around the guard', () => {
  assertRefused(decide(editCall('C:\\WORK\\Demo\\SRC\\App\\BILLING.JS'), WINDOWS), 'src/app/Billing.js');
});

test('on Windows, forward slashes do not get around the guard', () => {
  assertRefused(decide(editCall('C:/work/demo/src/app/Billing.js'), WINDOWS), 'src/app/Billing.js');
});

test('a path with ".." in it is judged by where it really points', () => {
  assertRefused(decide(editCall('C:\\work\\demo\\docs\\..\\src\\app\\Billing.js'), WINDOWS), 'src/app/Billing.js');
});

test('on Linux, the exact path is refused', () => {
  assertRefused(decide(editCall('/work/demo/src/app/Billing.js'), LINUX), 'src/app/Billing.js');
});

test('on Linux, letter case matters, so a differently cased name is another file', () => {
  assertAllowed(decide(editCall('/work/demo/src/app/billing.js'), LINUX));
});

test('an edit call with no path cannot be judged, so it is refused', () => {
  assertRefused(decide({ tool_name: 'Edit', tool_input: {} }, WINDOWS));
  assertRefused(decide({ tool_name: 'Edit' }, WINDOWS));
});

// ---------- edit tools: the guard's own files ----------

test('the reserved list itself cannot be edited', () => {
  assertRefused(decide(editCall('C:\\work\\demo\\docs\\workflow\\reserved-files.txt'), WINDOWS), 'docs/workflow/reserved-files.txt');
});

test('the verifier command list cannot be edited', () => {
  assertRefused(decide(editCall('C:\\work\\demo\\docs\\workflow\\verifier-commands.txt'), WINDOWS));
});

test('the settings file cannot be edited', () => {
  assertRefused(decide(editCall('C:\\work\\demo\\.claude\\settings.json'), WINDOWS));
});

test('nothing in the hooks folder can be edited', () => {
  assertRefused(decide(editCall('C:\\work\\demo\\.claude\\hooks\\guard.js'), WINDOWS), '.claude/hooks/');
});

test('the verifier\'s own instructions cannot be edited', () => {
  assertRefused(decide(editCall('C:\\work\\demo\\.claude\\agents\\chunk-verifier.md'), WINDOWS));
});

test('the guard\'s own files stay protected when the reserved list is empty', () => {
  assertRefused(decide(editCall('C:\\work\\demo\\.claude\\settings.json'), { ...WINDOWS, reserved: [] }));
});

// ---------- a broken guard blocks ----------

test('a missing reserved list blocks edits and says which file to fix', () => {
  assertRefused(decide(editCall('C:\\work\\demo\\src\\app\\Invoice.js'), { ...WINDOWS, reserved: null }), 'reserved-files.txt');
});

test('a missing verifier command list blocks edits and says which file to fix', () => {
  assertRefused(decide(editCall('C:\\work\\demo\\src\\app\\Invoice.js'), { ...WINDOWS, verifierCommands: null }), 'verifier-commands.txt');
});

test('a missing reserved list blocks shell commands too', () => {
  assertRefused(decide(shellCall('git status'), { ...WINDOWS, reserved: null }), 'reserved-files.txt');
});

// ---------- shell commands from the main AI ----------

test('an ordinary shell command is allowed', () => {
  assertAllowed(decide(shellCall('git status'), WINDOWS));
});

test('a shell command that names a reserved file is refused', () => {
  assertRefused(decide(shellCall('echo hello > src/app/Billing.js'), WINDOWS), 'src/app/Billing.js');
});

test('on Windows, backslashes and letter case in a command do not get around the guard', () => {
  assertRefused(decide(shellCall('copy x.js C:\\Work\\Demo\\SRC\\App\\billing.js'), WINDOWS), 'src/app/Billing.js');
});

test('a shell command that names a reserved folder is refused', () => {
  assertRefused(decide(shellCall('rm -r src/owner/old'), WINDOWS), 'src/owner/');
});

test('a shell command naming a different file with a similar name is allowed', () => {
  assertAllowed(decide(shellCall('node --test src/app/Billing.test.js'), WINDOWS));
});

test('running the guard\'s own tests from the shell is allowed', () => {
  assertAllowed(decide(shellCall('node --test .claude/hooks/guard-rules.test.js'), WINDOWS));
});

test('PowerShell and Monitor are treated as shell tools', () => {
  const command = 'Set-Content src/app/Billing.js "x"';
  assertRefused(decide({ tool_name: 'PowerShell', tool_input: { command } }, WINDOWS), 'src/app/Billing.js');
  assertRefused(decide({ tool_name: 'Monitor', tool_input: { command } }, WINDOWS), 'src/app/Billing.js');
});

test('a shell call with no command text cannot be judged, so it is refused', () => {
  assertRefused(decide({ tool_name: 'Bash', tool_input: {} }, WINDOWS));
  assertRefused(decide({ tool_name: 'Bash', tool_input: { command: 42 } }, WINDOWS));
});

test('another kind of agent is treated like the main AI', () => {
  assertAllowed(decide(shellCall('npm run build', { agent_type: 'Explore' }), WINDOWS));
});

// ---------- the verifier ----------

test('the verifier may never use an edit tool, even on an ordinary file', () => {
  assertRefused(decide(editCall('C:\\work\\demo\\src\\app\\Invoice.js', AS_VERIFIER), WINDOWS));
});

test('the verifier may run a command that is on its list', () => {
  assertAllowed(decide(shellCall('node --test tests/all.test.js', AS_VERIFIER), WINDOWS));
});

test('spaces around a listed command do not matter', () => {
  assertAllowed(decide(shellCall('  node --test tests/all.test.js  ', AS_VERIFIER), WINDOWS));
});

test('a listed command with something added to it is refused', () => {
  assertRefused(decide(shellCall('node --test tests/all.test.js && rm -rf src', AS_VERIFIER), WINDOWS));
});

test('the verifier may not run a command that is not on its list', () => {
  assertRefused(decide(shellCall('npm install', AS_VERIFIER), WINDOWS));
});

test('the verifier may run read-only git commands', () => {
  const readOnly = [
    'git status',
    'git status --porcelain',
    'git diff',
    'git diff --stat HEAD~1..HEAD',
    'git log --oneline -n 5',
    'git show --stat abc1234',
  ];
  for (const command of readOnly) {
    assertAllowed(decide(shellCall(command, AS_VERIFIER), WINDOWS));
  }
});

test('the verifier may not run git commands that change or write anything', () => {
  const unsafe = [
    'git commit -m x',
    'git checkout .',
    'git reset --hard',
    'git diff --output=report.txt',
    'git diff > report.txt',
    'git status; rm notes.txt',
    'git status && rm notes.txt',
    'git log | tee out.txt',
    'git show $(cat secret)',
  ];
  for (const command of unsafe) {
    assertRefused(decide(shellCall(command, AS_VERIFIER), WINDOWS));
  }
});

test('the verifier is recognised when it is shipped inside a plugin', () => {
  const fromPlugin = { agent_type: 'someplugin:chunk-verifier' };
  assertRefused(decide(shellCall('npm install', fromPlugin), WINDOWS));
  assertAllowed(decide(shellCall('git status', fromPlugin), WINDOWS));
});

test('an agent whose name only ends like the verifier is not the verifier', () => {
  assertAllowed(decide(shellCall('npm install', { agent_type: 'not-chunk-verifier' }), WINDOWS));
});
