'use strict';

// The rules of the tracker's data, kept free of files and HTTP so they can be tested directly.

// A unit is either something to learn or something to build. The page shows the two as separate groups.
const UNIT_KINDS = ['learn', 'build'];

class UnknownUnitError extends Error {
  constructor(unitId) {
    super(`No unit with the id "${unitId}".`);
    this.name = 'UnknownUnitError';
  }
}

class InvalidTrackerError extends Error {
  constructor(message) {
    super(message);
    this.name = 'InvalidTrackerError';
  }
}

/** A date as YYYY-MM-DD in local time, because "done on" means the day on the developer's own calendar. */
function toIsoDate(date) {
  const pad = (number) => String(number).padStart(2, '0');
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
}

function isNonEmptyString(value) {
  return typeof value === 'string' && value.trim().length > 0;
}

/**
 * Throws InvalidTrackerError when the data could not be shown or updated safely.
 * It runs on every read, so a hand edit that breaks the file is reported instead of half-rendered.
 */
function validateTracker(tracker) {
  if (tracker === null || typeof tracker !== 'object' || !Array.isArray(tracker.stages)) {
    throw new InvalidTrackerError('The tracker file needs a "stages" list.');
  }
  if (tracker.stages.length === 0) {
    throw new InvalidTrackerError('The tracker file needs at least one stage.');
  }

  const seenUnitIds = new Set();
  for (const stage of tracker.stages) {
    if (!isNonEmptyString(stage.name) || !Array.isArray(stage.units) || stage.units.length === 0) {
      throw new InvalidTrackerError('Every stage needs a name and at least one unit.');
    }
    for (const unit of stage.units) {
      if (!isNonEmptyString(unit.id) || !isNonEmptyString(unit.name)) {
        throw new InvalidTrackerError(`A unit in "${stage.name}" is missing its id or name.`);
      }
      if (!UNIT_KINDS.includes(unit.kind)) {
        throw new InvalidTrackerError(`The unit "${unit.id}" needs "kind" to be one of: ${UNIT_KINDS.join(', ')}.`);
      }
      if (typeof unit.done !== 'boolean') {
        throw new InvalidTrackerError(`The unit "${unit.id}" needs "done" to be true or false.`);
      }
      if (seenUnitIds.has(unit.id)) {
        throw new InvalidTrackerError(`The unit id "${unit.id}" is used twice.`);
      }
      seenUnitIds.add(unit.id);
    }
  }
  return tracker;
}

/**
 * Returns a new tracker with one unit marked done or not done. The tracker passed in is left unchanged.
 * Marking a done unit as done again keeps its first date.
 */
function setUnitDone(tracker, unitId, done, today) {
  let found = false;

  const stages = tracker.stages.map((stage) => ({
    ...stage,
    units: stage.units.map((unit) => {
      if (unit.id !== unitId) {
        return unit;
      }
      found = true;
      if (!done) {
        return { ...unit, done: false, doneOn: null };
      }
      return { ...unit, done: true, doneOn: unit.done && unit.doneOn ? unit.doneOn : toIsoDate(today) };
    }),
  }));

  if (!found) {
    throw new UnknownUnitError(unitId);
  }
  return { ...tracker, stages };
}

module.exports = { InvalidTrackerError, UNIT_KINDS, UnknownUnitError, setUnitDone, toIsoDate, validateTracker };
