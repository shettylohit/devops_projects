const test = require('node:test');
const assert = require('node:assert/strict');

test('application metadata is defined', () => {
  const app = require('../src/app');
  assert.equal(typeof app, 'function');
});
