'use strict';

// Tests for the toy chunk's one function.
// The toy chunk exists only to run the six-step loop end to end on something tiny.
// Run with:  node --test examples/toy-chunk/slugify.test.js

const test = require('node:test');
const assert = require('node:assert/strict');
const { slugify } = require('./slugify.js');

test('lowercases and joins words with a dash', () => {
  assert.equal(slugify('Hello World'), 'hello-world');
});

test('a run of spaces or punctuation becomes one dash', () => {
  assert.equal(slugify('Hello,   World!!  Again'), 'hello-world-again');
});

test('dashes at the start and end are removed', () => {
  assert.equal(slugify('  --Hello World--  '), 'hello-world');
});

test('digits are kept', () => {
  assert.equal(slugify('Version 2 of 10'), 'version-2-of-10');
});

test('an empty text gives an empty result', () => {
  assert.equal(slugify(''), '');
});

test('text with nothing usable gives an empty result', () => {
  assert.equal(slugify('!!! ???'), '');
});
