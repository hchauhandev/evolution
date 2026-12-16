'use strict';

const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');

const {
  InvalidChangeError,
  InvalidTrackerError,
  MAX_TEXT_LENGTH,
  UnknownEntryError,
  UnknownStepError,
  UnknownUnitError,
  addLogEntry,
  allEntries,
  removeLogEntry,
  resolveLogEntry,
  setStepDone,
  setUnitDone,
  toIsoDate,
  validateTracker,
} = require('./tracker-store');

const A_DAY = new Date(2026, 11, 16);

function sampleTracker() {
  return {
    title: 'Sample',
    log: [{ id: 'e1', date: '2026-12-01', type: 'decision', text: 'A project decision' }],
    stages: [
      {
        id: 'stage-1',
        name: 'First',
        units: [
          { id: 'a', kind: 'learn', name: 'Unit A', done: false, doneOn: null },
          { id: 'b', kind: 'build', name: 'Unit B', done: true, doneOn: '2026-12-01' },
        ],
      },
      {
        id: 'stage-2',
        name: 'Second',
        units: [
          { id: 'c', kind: 'build', name: 'Unit C', done: false, doneOn: null },
          {
            id: 'd',
            kind: 'build',
            name: 'Unit D',
            done: false,
            doneOn: null,
            steps: [
              { id: 's1', by: 'you', text: 'First step', done: true, doneOn: '2026-12-02' },
              { id: 's2', by: 'ai', text: 'Second step', done: false, doneOn: null },
            ],
            log: [{ id: 'e2', date: '2026-12-03', type: 'issue', text: 'Something got stuck' }],
          },
        ],
      },
    ],
  };
}

function unit(tracker, unitId) {
  return tracker.stages.flatMap((stage) => stage.units).find((candidate) => candidate.id === unitId);
}

test('a date is written as year, month and day in local time', () => {
  assert.equal(toIsoDate(new Date(2027, 0, 5)), '2027-01-05');
});

test('marking a unit done records the day', () => {
  const updated = setUnitDone(sampleTracker(), 'a', true, A_DAY);

  assert.deepEqual(unit(updated, 'a'), { id: 'a', kind: 'learn', name: 'Unit A', done: true, doneOn: '2026-12-16' });
});

test('marking a unit not done clears the day', () => {
  const updated = setUnitDone(sampleTracker(), 'b', false, A_DAY);

  assert.deepEqual(unit(updated, 'b'), { id: 'b', kind: 'build', name: 'Unit B', done: false, doneOn: null });
});

test('marking a done unit done again keeps its first day', () => {
  const updated = setUnitDone(sampleTracker(), 'b', true, A_DAY);

  assert.equal(unit(updated, 'b').doneOn, '2026-12-01');
});

test('only the named unit changes', () => {
  const updated = setUnitDone(sampleTracker(), 'c', true, A_DAY);

  assert.deepEqual(unit(updated, 'a'), unit(sampleTracker(), 'a'));
  assert.deepEqual(unit(updated, 'b'), unit(sampleTracker(), 'b'));
});

test('the tracker passed in is left unchanged', () => {
  const original = sampleTracker();

  setUnitDone(original, 'a', true, A_DAY);

  assert.deepEqual(original, sampleTracker());
});

test('an unknown unit id is refused', () => {
  assert.throws(() => setUnitDone(sampleTracker(), 'nope', true, A_DAY), UnknownUnitError);
});

test('a well-formed tracker passes validation', () => {
  assert.doesNotThrow(() => validateTracker(sampleTracker()));
});

test('a tracker without stages is refused', () => {
  assert.throws(() => validateTracker({ title: 'x' }), InvalidTrackerError);
  assert.throws(() => validateTracker({ stages: [] }), InvalidTrackerError);
  assert.throws(() => validateTracker(null), InvalidTrackerError);
});

test('a stage with no units is refused', () => {
  const tracker = sampleTracker();
  tracker.stages[1].units = [];

  assert.throws(() => validateTracker(tracker), InvalidTrackerError);
});

test('a unit id used twice is refused', () => {
  const tracker = sampleTracker();
  tracker.stages[1].units[0].id = 'a';

  assert.throws(() => validateTracker(tracker), /used twice/);
});

test('a unit whose "done" is not true or false is refused', () => {
  const tracker = sampleTracker();
  tracker.stages[0].units[0].done = 'yes';

  assert.throws(() => validateTracker(tracker), InvalidTrackerError);
});

test('a unit that is neither learning nor building is refused', () => {
  const tracker = sampleTracker();
  tracker.stages[0].units[0].kind = 'other';

  assert.throws(() => validateTracker(tracker), /kind/);

  delete tracker.stages[0].units[0].kind;
  assert.throws(() => validateTracker(tracker), /kind/);
});

// ----- Steps -----

test('ticking a step records the day and leaves the unit open while other steps remain', () => {
  const tracker = sampleTracker();
  tracker.stages[1].units[1].steps[0] = { id: 's1', by: 'you', text: 'First step', done: false, doneOn: null };

  const updated = setStepDone(tracker, 'd', 's1', true, A_DAY);

  assert.deepEqual(unit(updated, 'd').steps[0], { id: 's1', by: 'you', text: 'First step', done: true, doneOn: '2026-12-16' });
  assert.equal(unit(updated, 'd').done, false);
});

test('ticking the last step completes the unit on that day', () => {
  const updated = setStepDone(sampleTracker(), 'd', 's2', true, A_DAY);

  assert.equal(unit(updated, 'd').done, true);
  assert.equal(unit(updated, 'd').doneOn, '2026-12-16');
});

test('unticking a step reopens a completed unit', () => {
  const complete = setStepDone(sampleTracker(), 'd', 's2', true, A_DAY);

  const reopened = setStepDone(complete, 'd', 's1', false, A_DAY);

  assert.equal(unit(reopened, 'd').done, false);
  assert.equal(unit(reopened, 'd').doneOn, null);
  assert.deepEqual(unit(reopened, 'd').steps[0], { id: 's1', by: 'you', text: 'First step', done: false, doneOn: null });
});

test('ticking a ticked step again keeps its first day', () => {
  const updated = setStepDone(sampleTracker(), 'd', 's1', true, A_DAY);

  assert.equal(unit(updated, 'd').steps[0].doneOn, '2026-12-02');
});

test('an unknown step or unit is refused', () => {
  assert.throws(() => setStepDone(sampleTracker(), 'd', 'nope', true, A_DAY), UnknownStepError);
  assert.throws(() => setStepDone(sampleTracker(), 'a', 's1', true, A_DAY), UnknownStepError);
  assert.throws(() => setStepDone(sampleTracker(), 'nope', 's1', true, A_DAY), UnknownUnitError);
});

test('a unit with steps cannot be marked done directly', () => {
  assert.throws(() => setUnitDone(sampleTracker(), 'd', true, A_DAY), InvalidChangeError);
});

test('changing a step leaves the tracker passed in unchanged', () => {
  const original = sampleTracker();

  setStepDone(original, 'd', 's2', true, A_DAY);

  assert.deepEqual(original, sampleTracker());
});

test('a unit whose "done" disagrees with its steps is refused', () => {
  const tracker = sampleTracker();
  tracker.stages[1].units[1].done = true;

  assert.throws(() => validateTracker(tracker), /exactly when all of its steps/);
});

test('a broken step is refused', () => {
  const withStep = (step) => {
    const tracker = sampleTracker();
    tracker.stages[1].units[1].steps[1] = step;
    return tracker;
  };

  assert.throws(() => validateTracker(withStep({ id: 's2', done: false })), /id or text/);
  assert.throws(() => validateTracker(withStep({ id: 's2', text: 'x', done: 'no' })), /true or false/);
  assert.throws(() => validateTracker(withStep({ id: 's2', text: 'x', by: 'nobody', done: false })), /"by"/);
  assert.throws(() => validateTracker(withStep({ id: 's1', text: 'x', done: false })), /used twice/);
});

// ----- The journal -----

test('an entry is added to a unit with the next id and the day', () => {
  const updated = addLogEntry(sampleTracker(), { unitId: 'a', type: 'success', text: '  It   worked \n first time ' }, A_DAY);

  assert.deepEqual(unit(updated, 'a').log, [{ id: 'e3', date: '2026-12-16', type: 'success', text: 'It worked first time' }]);
});

test('an entry with no unit goes to the project journal', () => {
  const updated = addLogEntry(sampleTracker(), { type: 'note', text: 'About the whole project' }, A_DAY);

  assert.equal(updated.log.length, 2);
  assert.deepEqual(updated.log[1], { id: 'e3', date: '2026-12-16', type: 'note', text: 'About the whole project' });
});

test('entries are appended in the order they were written', () => {
  const once = addLogEntry(sampleTracker(), { unitId: 'd', type: 'note', text: 'One' }, A_DAY);
  const twice = addLogEntry(once, { unitId: 'd', type: 'note', text: 'Two' }, A_DAY);

  assert.deepEqual(unit(twice, 'd').log.map((entry) => entry.id), ['e2', 'e3', 'e4']);
});

test('an entry without a known type, without text, or with too much text is refused', () => {
  const add = (entry) => () => addLogEntry(sampleTracker(), entry, A_DAY);

  assert.throws(add({ unitId: 'a', type: 'rant', text: 'x' }), InvalidChangeError);
  assert.throws(add({ unitId: 'a', type: 'note', text: '   ' }), InvalidChangeError);
  assert.throws(add({ unitId: 'a', type: 'note' }), InvalidChangeError);
  assert.throws(add({ unitId: 'a', type: 'note', text: 'x'.repeat(MAX_TEXT_LENGTH + 1) }), /at most/);
  assert.throws(add({ unitId: 'nope', type: 'note', text: 'x' }), UnknownUnitError);
});

test('an issue is marked solved with how it was solved', () => {
  const updated = resolveLogEntry(sampleTracker(), 'e2', 'Restarted it', A_DAY);

  assert.deepEqual(unit(updated, 'd').log[0], {
    id: 'e2',
    date: '2026-12-03',
    type: 'issue',
    text: 'Something got stuck',
    resolvedOn: '2026-12-16',
    resolution: 'Restarted it',
  });
});

test('solving needs an issue, an explanation and an entry that exists', () => {
  assert.throws(() => resolveLogEntry(sampleTracker(), 'e1', 'x', A_DAY), /Only an issue/);
  assert.throws(() => resolveLogEntry(sampleTracker(), 'e2', '  ', A_DAY), InvalidChangeError);
  assert.throws(() => resolveLogEntry(sampleTracker(), 'e9', 'x', A_DAY), UnknownEntryError);
});

test('an entry is removed wherever it lives, and nothing else changes', () => {
  const withoutProjectEntry = removeLogEntry(sampleTracker(), 'e1');
  const withoutUnitEntry = removeLogEntry(sampleTracker(), 'e2');

  assert.deepEqual(withoutProjectEntry.log, []);
  assert.deepEqual(unit(withoutProjectEntry, 'd'), unit(sampleTracker(), 'd'));
  assert.deepEqual(unit(withoutUnitEntry, 'd').log, []);
  assert.deepEqual(unit(withoutUnitEntry, 'a'), unit(sampleTracker(), 'a'));
  assert.throws(() => removeLogEntry(sampleTracker(), 'e9'), UnknownEntryError);
});

test('changing the journal leaves the tracker passed in unchanged', () => {
  const original = sampleTracker();

  addLogEntry(original, { unitId: 'd', type: 'note', text: 'x' }, A_DAY);
  resolveLogEntry(original, 'e2', 'x', A_DAY);
  removeLogEntry(original, 'e1');

  assert.deepEqual(original, sampleTracker());
});

test('a broken journal entry is refused', () => {
  const withEntry = (entry) => {
    const tracker = sampleTracker();
    tracker.stages[0].units[0].log = [entry];
    return tracker;
  };

  assert.throws(() => validateTracker(withEntry({ id: 'e5', date: '2026-12-01', type: 'note' })), /id or text/);
  assert.throws(() => validateTracker(withEntry({ id: 'e5', date: '2026-12-01', type: 'rant', text: 'x' })), /"type"/);
  assert.throws(() => validateTracker(withEntry({ id: 'e5', date: '1 Dec', type: 'note', text: 'x' })), /"date"/);
  assert.throws(() => validateTracker(withEntry({ id: 'e1', date: '2026-12-01', type: 'note', text: 'x' })), /used twice/);
});

// ----- The real file -----

test('the real tracker file gives every tile a short plan', () => {
  const tracker = validateTracker(JSON.parse(fs.readFileSync(path.join(__dirname, 'tracker.json'), 'utf8')));

  for (const candidate of tracker.stages.flatMap((stage) => stage.units)) {
    if (candidate.kind === 'build') {
      // Few enough steps to read at a glance, and each one short enough to fit on a line or two.
      assert.ok(candidate.steps.length >= 3 && candidate.steps.length <= 7, `${candidate.id} has ${candidate.steps.length} steps`);
      assert.ok(candidate.steps.every((step) => step.text.length <= 110), `${candidate.id} has a long step`);
      assert.ok(candidate.outcome, `${candidate.id} needs an outcome`);
    } else {
      // Learning is a list of concepts to understand, not a checklist to tick through.
      assert.equal(candidate.steps, undefined, `${candidate.id} must not have steps`);
      assert.ok(candidate.topics.length >= 3, `${candidate.id} needs its topics`);
      assert.ok(candidate.topics.every((topic) => topic.question), `${candidate.id} has a topic without its question`);
    }
  }
  assert.ok(allEntries(tracker).every((entry) => entry.text.length <= MAX_TEXT_LENGTH));
});

test('the real tracker file is valid and keeps each stage short', () => {
  const tracker = JSON.parse(fs.readFileSync(path.join(__dirname, 'tracker.json'), 'utf8'));

  validateTracker(tracker);
  assert.equal(tracker.stages.length, 5);
  for (const stage of tracker.stages) {
    // A stage is meant to fit on one screen and stay encouraging, so each of its two groups holds only a few units.
    const build = stage.units.filter((candidate) => candidate.kind === 'build').length;
    const learn = stage.units.filter((candidate) => candidate.kind === 'learn').length;
    assert.ok(build >= 3 && build <= 6, `${stage.name} has ${build} build units`);
    assert.ok(learn <= 3, `${stage.name} has ${learn} learning units`);
  }
});
