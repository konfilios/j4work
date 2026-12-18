// Tests of the simulated map (table.js): node --test docs/how-it-works/interactive/test/ (node 20 or newer, no packages).
// The replay gate is the only proof that the port follows the Java rules: every operation of every recorded trace is
// fed to a new simulated map and every step it produces must equal the recorded one.
"use strict";
const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const vm = require("node:vm");

const directory = path.join(__dirname, "..");
const table = require(path.join(directory, "table.js"));

function loadTraces() {
  const window = {};
  vm.runInNewContext(fs.readFileSync(path.join(directory, "traces.js"), "utf8"), {window: window},
    {filename: "traces.js"});
  assert.ok(window.J4WORK_TRACES, "traces.js assigns window.J4WORK_TRACES");
  return window.J4WORK_TRACES;
}

const traces = loadTraces();

/** Both sides pass through JSON so that undefined and null cannot hide a difference. */
function normalised(value) {
  return JSON.parse(JSON.stringify(value));
}

function apply(live, step) {
  switch (step.op) {
    case "PUT": return live.put(Number(step.key));
    case "REMOVE": return live.remove(Number(step.key));
    case "GET": return live.get(Number(step.key));
    case "ITERATE": return live.iterate();
    default: throw new Error("cannot replay " + step.op);
  }
}

function replay(trace) {
  const live = table.createTable(trace.capacityRequest);
  assert.deepStrictEqual(normalised(live.steps()[0]), normalised(trace.steps[0]),
    trace.name + " step 0 (NEW)");
  trace.steps.slice(1).forEach(function (recorded) {
    const produced = apply(live, recorded);
    assert.deepStrictEqual(normalised(produced), normalised(recorded),
      trace.name + " step " + recorded.index + " (" + recorded.op + " " + recorded.key + ")");
  });
  return live;
}

test("the recorded traces carry the capacity request the replay needs", () => {
  assert.equal(traces.length, 8);
  traces.forEach(function (trace) {
    assert.ok(trace.capacityRequest === null || Number.isInteger(trace.capacityRequest), trace.name);
  });
});

traces.forEach(function (trace) {
  test("replay of " + trace.name + ": every step the simulation produces equals the recorded step", () => {
    const live = replay(trace);
    assert.equal(live.steps().length, trace.steps.length);
    live.steps().forEach(function (step, position) { assert.equal(step.index, position); });
  });
});

test("keys are parsed as decimal 32-bit integers and nothing else", () => {
  assert.deepEqual(table.parseKey("7"), {key: 7});
  assert.deepEqual(table.parseKey(" 7 "), {key: 7});
  assert.deepEqual(table.parseKey("-1"), {key: -1});
  assert.deepEqual(table.parseKey("007"), {key: 7});
  assert.deepEqual(table.parseKey("2147483647"), {key: 2147483647});
  assert.deepEqual(table.parseKey("-2147483648"), {key: -2147483648});
  assert.equal(Object.is(table.parseKey("-0").key, 0), true);
  ["2147483648", "-2147483649", "99999999999999999999"].forEach(function (text) {
    const parsed = table.parseKey(text);
    assert.equal(parsed.key, undefined, text);
    assert.match(parsed.error, /32-bit integer/, text);
  });
  ["1.5", "0x10", "", "   ", "abc", "1e3", "+5", "- 1", "1 2", "--1", "5a"].forEach(function (text) {
    const parsed = table.parseKey(text);
    assert.equal(parsed.key, undefined, JSON.stringify(text));
    assert.ok(typeof parsed.error === "string" && parsed.error.length > 0, JSON.stringify(text));
  });
});

test("the capacity field is empty for a default map, else a whole number up to the limit", () => {
  assert.deepEqual(table.parseCapacity(""), {capacity: null});
  assert.deepEqual(table.parseCapacity("  "), {capacity: null});
  assert.deepEqual(table.parseCapacity("32"), {capacity: 32});
  assert.deepEqual(table.parseCapacity("0"), {capacity: 0});
  assert.deepEqual(table.parseCapacity("100"), {capacity: 100});
  assert.equal(table.MAX_CAPACITY_REQUEST, 100);
  ["101", "-1", "1.5", "abc", "0x10"].forEach(function (text) {
    assert.ok(typeof table.parseCapacity(text).error === "string", text);
  });
});

test("the capacity request decides the first table length like the Java constructor", () => {
  const lengths = {};
  [null, 0, 1, 12, 13, 32, 100].forEach(function (request) {
    const live = table.createTable(request);
    live.put(1);
    lengths[String(request)] = live.state().length;
  });
  assert.deepEqual(lengths, {null: 16, 0: 2, 1: 2, 12: 32, 13: 32, 32: 64, 100: 256});
  assert.throws(() => table.createTable(-1), RangeError);
});

test("a duplicate put returns the previous value and changes nothing", () => {
  const live = table.createTable(null);
  live.put(5);
  const before = normalised(live.state());
  const again = live.put(5);
  assert.equal(again.result, "v5");
  assert.deepEqual(again.touchedSlots, []);
  assert.equal(again.resized, false);
  assert.deepEqual(normalised(again.state), before);
});

test("removing a missing key returns null, touches nothing and changes nothing", () => {
  const live = table.createTable(null);
  live.put(5);
  const before = normalised(live.state());
  const missing = live.remove(6);
  assert.equal(missing.result, "null");
  assert.deepEqual(missing.touchedSlots, []);
  assert.deepEqual(normalised(missing.state), before);
  const removed = live.remove(5);
  assert.equal(removed.result, "v5");
  assert.deepEqual(removed.touchedSlots, [5]);
  assert.equal(removed.state.mappings, 0);
});

test("a map with no table yet: get finds nothing and touches no slot, remove and iterate change nothing", () => {
  const live = table.createTable(null);
  const get = live.get(1);
  assert.equal(get.result, "null");
  assert.deepEqual(get.touchedSlots, []);
  assert.deepEqual(get.path, []);
  assert.equal(get.state.length, 0);
  const remove = live.remove(1);
  assert.equal(remove.result, "null");
  assert.deepEqual(remove.touchedSlots, []);
  const iterate = live.iterate();
  assert.deepEqual(iterate.path, []);
  assert.deepEqual(iterate.touchedSlots, []);
  assert.equal(live.state().length, 0);
});

test("steps are appended: the list grows by one per operation and the indices are 0 to n-1", () => {
  const live = table.createTable(null);
  assert.equal(live.steps().length, 1);
  assert.equal(live.steps()[0].op, "NEW");
  live.put(1);
  live.get(1);
  live.iterate();
  live.remove(1);
  const steps = live.steps();
  assert.equal(steps.length, 5);
  assert.deepEqual(steps.map(function (step) { return step.index; }), [0, 1, 2, 3, 4]);
  assert.deepEqual(normalised(live.state()), normalised(steps[4].state));
});

test("every produced step has exactly the fields of a recorded step, in order", () => {
  const live = table.createTable(null);
  const produced = live.put(3);
  assert.deepEqual(Object.keys(produced), Object.keys(traces[0].steps[1]));
  assert.deepEqual(Object.keys(produced.state), Object.keys(traces[0].steps[1].state));
  assert.deepEqual(Object.keys(produced.state.slots[3]), Object.keys(traces[0].steps[1].state.slots[3]));
});

test("negative and large keys land where the spread hash says", () => {
  const live = table.createTable(null);
  // -1 spreads to 0x7fff0000 (the sign bit is cleared) and so lands in slot 0 of 16; 65536 spreads to 65537
  const negative = live.put(-1);
  assert.equal(negative.state.slots[0].chain[0].hash, 2147418112);
  assert.equal(negative.state.slots[0].chain[0].key, "-1");
  const big = live.put(65536);
  assert.equal(big.state.slots[1].chain[0].hash, 65537);
  const extreme = live.put(-2147483648);
  assert.equal(extreme.state.slots[0].chain[1].hash, 32768);
});
