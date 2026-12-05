const assert = require('node:assert/strict');
const { test } = require('node:test');
const { webcrypto } = require('node:crypto');
const { Clarity } = require('../dist/plugin.cjs.js');

// Browsers omit crypto.randomUUID outside secure contexts (for example a dev
// server reached over http on a LAN address); getRandomValues stays available.
const scripts = [{ parentNode: { insertBefore: (node) => scripts.push(node) } }];
global.window = { crypto: { getRandomValues: (array) => webcrypto.getRandomValues(array) } };
global.document = {
  getElementById: (id) => scripts.find((node) => node.id === id) ?? null,
  createElement: () => ({}),
  getElementsByTagName: () => scripts,
};
const calls = () => (window.clarity?.q ?? []).map((entry) => Array.from(entry));

test('session-first identify works without crypto.randomUUID', async () => {
  await Clarity.initialize({ projectId: 'demo123' });
  await Clarity.setCustomSessionId({ customSessionId: 'session-a' });
  const [method, userId, sessionId] = calls().at(-1);
  assert.equal(method, 'identify');
  assert.match(userId, /^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/);
  assert.equal(sessionId, 'session-a');
});
