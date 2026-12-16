'use strict';

// The rules of the tracker's data, kept free of files and HTTP so they can be tested directly.
// Every function that changes something returns a new tracker and leaves the one passed in untouched.

// A unit is either something to learn or something to build. The page shows the two as separate groups.
const UNIT_KINDS = ['learn', 'build'];

// Who does a step. The plan splits every chunk between the developer and the AI.
const STEP_OWNERS = ['you', 'ai', 'both'];

// What a journal entry records.
const LOG_TYPES = ['decision', 'issue', 'success', 'note'];

// The journal is meant to be read quickly, so one entry stays short.
const MAX_TEXT_LENGTH = 500;

class UnknownUnitError extends Error {
  constructor(unitId) {
    super(`No unit with the id "${unitId}".`);
    this.name = 'UnknownUnitError';
  }
}

class UnknownStepError extends Error {
  constructor(unitId, stepId) {
    super(`The unit "${unitId}" has no step with the id "${stepId}".`);
    this.name = 'UnknownStepError';
  }
}

class UnknownEntryError extends Error {
  constructor(entryId) {
    super(`No journal entry with the id "${entryId}".`);
    this.name = 'UnknownEntryError';
  }
}

/** The stored file is wrong, for example after a hand edit. */
class InvalidTrackerError extends Error {
  constructor(message) {
    super(message);
    this.name = 'InvalidTrackerError';
  }
}

/** The file is fine, but the change that was asked for is not allowed. */
class InvalidChangeError extends Error {
  constructor(message) {
    super(message);
    this.name = 'InvalidChangeError';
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

function hasSteps(unit) {
  return Array.isArray(unit.steps) && unit.steps.length > 0;
}

function allUnits(tracker) {
  return tracker.stages.flatMap((stage) => stage.units);
}

/** Every journal entry: the project's own, then each unit's. */
function allEntries(tracker) {
  return [...(tracker.log || []), ...allUnits(tracker).flatMap((unit) => unit.log || [])];
}

// ----- Checking the stored file -----

function validateSteps(unit) {
  if (unit.steps === undefined) {
    return;
  }
  if (!Array.isArray(unit.steps)) {
    throw new InvalidTrackerError(`The unit "${unit.id}" needs "steps" to be a list.`);
  }
  const seenStepIds = new Set();
  for (const step of unit.steps) {
    if (step === null || !isNonEmptyString(step.id) || !isNonEmptyString(step.text)) {
      throw new InvalidTrackerError(`A step of "${unit.id}" is missing its id or text.`);
    }
    if (typeof step.done !== 'boolean') {
      throw new InvalidTrackerError(`The step "${step.id}" of "${unit.id}" needs "done" to be true or false.`);
    }
    if (step.by !== undefined && !STEP_OWNERS.includes(step.by)) {
      throw new InvalidTrackerError(`The step "${step.id}" of "${unit.id}" needs "by" to be one of: ${STEP_OWNERS.join(', ')}.`);
    }
    if (seenStepIds.has(step.id)) {
      throw new InvalidTrackerError(`The step id "${step.id}" is used twice in "${unit.id}".`);
    }
    seenStepIds.add(step.id);
  }
  // The steps decide whether the unit is done. A file that says otherwise would show two different truths.
  if (hasSteps(unit) && unit.done !== unit.steps.every((step) => step.done)) {
    throw new InvalidTrackerError(`The unit "${unit.id}" must be done exactly when all of its steps are done.`);
  }
}

function validateTopics(unit) {
  if (unit.topics === undefined) {
    return;
  }
  if (!Array.isArray(unit.topics) || unit.topics.some((topic) => topic === null || !isNonEmptyString(topic.name))) {
    throw new InvalidTrackerError(`The unit "${unit.id}" needs "topics" to be a list of topics with a name.`);
  }
}

function validateLog(log, where, seenEntryIds) {
  if (log === undefined) {
    return;
  }
  if (!Array.isArray(log)) {
    throw new InvalidTrackerError(`The journal of ${where} needs to be a list.`);
  }
  for (const entry of log) {
    if (entry === null || !isNonEmptyString(entry.id) || !isNonEmptyString(entry.text)) {
      throw new InvalidTrackerError(`A journal entry of ${where} is missing its id or text.`);
    }
    if (!LOG_TYPES.includes(entry.type)) {
      throw new InvalidTrackerError(`The journal entry "${entry.id}" needs "type" to be one of: ${LOG_TYPES.join(', ')}.`);
    }
    if (!/^\d{4}-\d{2}-\d{2}$/.test(entry.date)) {
      throw new InvalidTrackerError(`The journal entry "${entry.id}" needs "date" as YYYY-MM-DD.`);
    }
    if (seenEntryIds.has(entry.id)) {
      throw new InvalidTrackerError(`The journal entry id "${entry.id}" is used twice.`);
    }
    seenEntryIds.add(entry.id);
  }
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
  const seenEntryIds = new Set();
  validateLog(tracker.log, 'the project', seenEntryIds);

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
      validateSteps(unit);
      validateTopics(unit);
      validateLog(unit.log, `"${unit.id}"`, seenEntryIds);
    }
  }
  return tracker;
}

// ----- Units and steps -----

/** Marks a unit or a step. Marking something done again keeps its first day. */
function withDone(item, done, today) {
  if (!done) {
    return { ...item, done: false, doneOn: null };
  }
  return { ...item, done: true, doneOn: item.done && item.doneOn ? item.doneOn : toIsoDate(today) };
}

function changeUnit(tracker, unitId, change) {
  let found = false;
  const stages = tracker.stages.map((stage) => ({
    ...stage,
    units: stage.units.map((unit) => {
      if (unit.id !== unitId) {
        return unit;
      }
      found = true;
      return change(unit);
    }),
  }));
  if (!found) {
    throw new UnknownUnitError(unitId);
  }
  return { ...tracker, stages };
}

/** Marks a unit that has no steps. A unit with steps is decided by its steps, so it is refused here. */
function setUnitDone(tracker, unitId, done, today) {
  return changeUnit(tracker, unitId, (unit) => {
    if (hasSteps(unit)) {
      throw new InvalidChangeError(`"${unit.name}" is complete when all of its steps are ticked.`);
    }
    return withDone(unit, done, today);
  });
}

/** Marks one step, and with it the unit: the unit is done exactly when every step is. */
function setStepDone(tracker, unitId, stepId, done, today) {
  return changeUnit(tracker, unitId, (unit) => {
    const steps = unit.steps || [];
    if (!steps.some((step) => step.id === stepId)) {
      throw new UnknownStepError(unitId, stepId);
    }
    const updatedSteps = steps.map((step) => (step.id === stepId ? withDone(step, done, today) : step));
    return withDone({ ...unit, steps: updatedSteps }, updatedSteps.every((step) => step.done), today);
  });
}

// ----- The journal -----

function cleanText(value, what) {
  if (!isNonEmptyString(value)) {
    throw new InvalidChangeError(`${what} cannot be empty.`);
  }
  const text = value.trim().replace(/\s+/g, ' ');
  if (text.length > MAX_TEXT_LENGTH) {
    throw new InvalidChangeError(`${what} can be at most ${MAX_TEXT_LENGTH} characters.`);
  }
  return text;
}

// Entry ids are "e1", "e2" and so on across the whole file, so one id names one entry wherever it lives.
function nextEntryId(tracker) {
  const numbers = allEntries(tracker).map((entry) => {
    const match = /^e(\d+)$/.exec(entry.id);
    return match ? Number(match[1]) : 0;
  });
  return `e${Math.max(0, ...numbers) + 1}`;
}

/** Adds an entry to a unit's journal, or to the project's own journal when no unit is named. */
function addLogEntry(tracker, { unitId, type, text }, today) {
  if (!LOG_TYPES.includes(type)) {
    throw new InvalidChangeError(`An entry needs a type: ${LOG_TYPES.join(', ')}.`);
  }
  const entry = { id: nextEntryId(tracker), date: toIsoDate(today), type, text: cleanText(text, 'An entry') };

  if (unitId === undefined || unitId === null) {
    return { ...tracker, log: [...(tracker.log || []), entry] };
  }
  return changeUnit(tracker, unitId, (unit) => ({ ...unit, log: [...(unit.log || []), entry] }));
}

/** Applies a change to one entry wherever it lives. A change that returns null removes the entry. */
function changeEntry(tracker, entryId, change) {
  let found = false;
  const inLog = (holder) => {
    if (!Array.isArray(holder.log)) {
      return holder;
    }
    const log = holder.log.flatMap((entry) => {
      if (entry.id !== entryId) {
        return [entry];
      }
      found = true;
      const changed = change(entry);
      return changed === null ? [] : [changed];
    });
    return { ...holder, log };
  };

  const updated = inLog({
    ...tracker,
    stages: tracker.stages.map((stage) => ({ ...stage, units: stage.units.map(inLog) })),
  });
  if (!found) {
    throw new UnknownEntryError(entryId);
  }
  return updated;
}

/** Marks an issue solved, with how it was solved. That second half is what makes an issue worth reading later. */
function resolveLogEntry(tracker, entryId, resolution, today) {
  return changeEntry(tracker, entryId, (entry) => {
    if (entry.type !== 'issue') {
      throw new InvalidChangeError('Only an issue can be marked solved.');
    }
    return { ...entry, resolvedOn: toIsoDate(today), resolution: cleanText(resolution, 'How it was solved') };
  });
}

function removeLogEntry(tracker, entryId) {
  return changeEntry(tracker, entryId, () => null);
}

module.exports = {
  InvalidChangeError,
  InvalidTrackerError,
  LOG_TYPES,
  MAX_TEXT_LENGTH,
  STEP_OWNERS,
  UNIT_KINDS,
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
};
