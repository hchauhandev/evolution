'use strict';

const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');

const { InvalidTrackerError, UnknownUnitError, setUnitDone, toIsoDate, validateTracker } = require('./tracker-store');

const A_DAY = new Date(2026, 11, 16);

function sampleTracker() {
  return {
    title: 'Sample',
    stages: [
      {
        id: 'stage-1',
        name: 'First',
        units: [
          { id: 'a', kind: 'learn', name: 'Unit A', done: false, doneOn: null },
          { id: 'b', kind: 'build', name: 'Unit B', done: true, doneOn: '2026-12-01' },
        ],
      },
      { id: 'stage-2', name: 'Second', units: [{ id: 'c', kind: 'build', name: 'Unit C', done: false, doneOn: null }] },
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
