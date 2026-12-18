// Tests of the interactive player: node --test docs/how-it-works/interactive/test/ (node 20 or newer, no packages).
"use strict";
const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const vm = require("node:vm");

const directory = path.join(__dirname, "..");
const player = require(path.join(directory, "player.js"));

function loadGlobal(file, name) {
  const window = {};
  vm.runInNewContext(fs.readFileSync(path.join(directory, file), "utf8"), {window: window}, {filename: file});
  assert.ok(window[name], file + " assigns window." + name);
  return window[name];
}

const legend = loadGlobal("legend.js", "J4WORK_LEGEND");
const traces = loadGlobal("traces.js", "J4WORK_TRACES");

function layoutOf(trace, index) {
  const step = trace.steps[index];
  const previous = index > 0 ? trace.steps[index - 1].state : null;
  return player.layoutState(step.state, legend, player.marksOf(step, previous));
}

function everyStep(visit) {
  traces.forEach(function (trace) {
    trace.steps.forEach(function (step, index) {
      visit(trace, step, index, layoutOf(trace, index));
    });
  });
}

function overlaps(first, second) {
  return first.x < second.x + second.width && second.x < first.x + first.width
    && first.y < second.y + second.height && second.y < first.y + first.height;
}

test("the generated inputs hold eight traces that start with the empty map", () => {
  assert.equal(traces.length, 8);
  traces.forEach((trace) => {
    assert.equal(trace.steps[0].op, "NEW");
    assert.equal(trace.steps[0].state.length, 0);
    assert.equal(trace.steps[trace.steps.length - 1].op, "ITERATE");
  });
  assert.equal(legend.width, 960);
  assert.equal(legend.fontSize, 12);
});

test("no two boxes of a layout overlap, in any step of any trace", () => {
  everyStep((trace, step, index, layout) => {
    for (let first = 0; first < layout.boxes.length; first += 1) {
      for (let second = first + 1; second < layout.boxes.length; second += 1) {
        assert.ok(!overlaps(layout.boxes[first], layout.boxes[second]),
          trace.name + " step " + index + ": " + layout.boxes[first].id + " overlaps " + layout.boxes[second].id);
      }
    }
  });
});

test("every box lies inside the drawing", () => {
  everyStep((trace, step, index, layout) => {
    layout.boxes.forEach((placed) => {
      const where = trace.name + " step " + index + ": " + placed.id;
      assert.ok(placed.x >= 0 && placed.y >= 0, where);
      assert.ok(placed.x + placed.width <= layout.width && placed.y + placed.height <= layout.height, where);
    });
  });
});

test("every chain node sits right of its slot, and a bin starts right of the slot column", () => {
  everyStep((trace, step, index, layout) => {
    const slots = new Map();
    layout.boxes.filter((placed) => placed.role === "slot").forEach((placed) => slots.set(placed.slot, placed));
    layout.boxes.filter((placed) => placed.role !== "slot").forEach((placed) => {
      const slot = slots.get(placed.slot);
      assert.ok(placed.x >= slot.x + slot.width, trace.name + " step " + index + ": " + placed.id);
    });
  });
});

test("slots are drawn top to bottom, each slot of the table once, in a box of its own or in a collapsed run", () => {
  everyStep((trace, step, index, layout) => {
    const slots = layout.boxes.filter((placed) => placed.role === "slot");
    let next = 0;
    slots.forEach((placed) => {
      assert.equal(placed.slot, next, trace.name + " step " + index);
      next = (placed.lastSlot === undefined ? placed.slot : placed.lastSlot) + 1;
    });
    assert.equal(next, step.state.length, trace.name + " step " + index);
  });
});

test("a run of more than three empty slots is one dashed box, and never swallows an occupied or touched slot", () => {
  let runs = 0;
  everyStep((trace, step, index, layout) => {
    const touched = new Set(step.touchedSlots);
    layout.boxes.filter((placed) => placed.lastSlot !== undefined).forEach((run) => {
      runs += 1;
      assert.equal(run.kind, "EMPTY_SLOT");
      assert.ok(run.lastSlot - run.slot + 1 > 3);
      assert.equal(run.lines[0].text, run.slot + "\u2026" + run.lastSlot);
      for (let slot = run.slot; slot <= run.lastSlot; slot += 1) {
        assert.equal(step.state.slots[slot].kind, "EMPTY_SLOT", trace.name + " step " + index + " slot " + slot);
        assert.ok(!touched.has(slot));
      }
    });
  });
  assert.ok(runs > 0);
});

test("the tree bin of step 10 of the tree trace is two slot boxes: slot 0 and the run 1 to 63", () => {
  const layout = layoutOf(traces[2], 10);
  const slots = layout.boxes.filter((placed) => placed.role === "slot");
  assert.deepEqual(slots.map((placed) => placed.lines[0].text), ["0", "1\u202663"]);
  assert.ok(layout.height < 700, "the page is no longer thousands of units tall: " + layout.height);
});

test("a lookup that misses an empty slot draws that slot on its own, highlighted", () => {
  const layout = layoutOf(traces[0], 11);
  const six = layout.boxes.find((placed) => placed.id === "slot-6");
  assert.ok(six && six.highlighted && six.kind === "EMPTY_SLOT");
  const run = layout.boxes.filter((placed) => placed.lastSlot !== undefined);
  assert.deepEqual(run.map((placed) => placed.id), []);
});

test("every child of a tree node is below its parent", () => {
  let checked = 0;
  everyStep((trace, step, index, layout) => {
    const byId = new Map(layout.boxes.map((placed) => [placed.id, placed]));
    layout.boxes.filter((placed) => placed.parentId).forEach((child) => {
      const parent = byId.get(child.parentId);
      assert.ok(parent, "parent of " + child.id);
      assert.ok(child.y >= parent.y + parent.height, trace.name + " step " + index + ": " + child.id);
      checked += 1;
    });
  });
  assert.ok(checked > 10, "the traces contain tree nodes");
});

test("the text of every box fits inside it", () => {
  everyStep((trace, step, index, layout) => {
    layout.boxes.forEach((placed) => {
      placed.lines.forEach((line) => {
        assert.ok(player.textWidth(line.text, line.size) <= placed.width - 8,
          trace.name + " step " + index + ": '" + line.text + "' does not fit " + placed.id);
      });
    });
  });
});

test("every kind a layout draws is in the legend", () => {
  everyStep((trace, step, index, layout) => {
    layout.boxes.forEach((placed) => assert.ok(legend.kinds[placed.kind], placed.kind));
    layout.lines.forEach((line) => assert.ok(legend.kinds[line.kind], line.kind));
  });
});

function assertWellFormed(svg, where) {
  const stack = [];
  const tags = svg.match(/<[^>]+>/g);
  assert.ok(tags && tags.length > 0, where);
  tags.forEach((tag) => {
    if (tag.startsWith("<?")) { return; }
    const name = /^<\/?([a-zA-Z][a-zA-Z0-9]*)/.exec(tag)[1];
    if (tag.startsWith("</")) {
      assert.equal(stack.pop(), name, where + ": closing " + tag);
    } else if (!tag.endsWith("/>")) {
      stack.push(name);
    }
  });
  assert.deepEqual(stack, [], where + ": unclosed tags");
  assert.ok(!/&(?!amp;|lt;|gt;|quot;)/.test(svg), where + ": a bare ampersand");
}

test("the SVG of every step of every trace is well formed", () => {
  everyStep((trace, step, index, layout) => {
    const svg = player.renderSvg(layout);
    assertWellFormed(svg, trace.name + " step " + index);
    assert.ok(svg.startsWith("<svg "));
    assert.ok(svg.includes('fill="white"'), "a white backing");
  });
});

test("the SVG paints only with colours of the legend", () => {
  const allowed = new Set(["white", "none"]);
  Object.values(legend.kinds).forEach((entry) => {
    allowed.add(entry.fill);
    allowed.add(entry.stroke);
    allowed.add(entry.text);
  });
  allowed.add(legend.text);
  allowed.add(legend.lightText);
  allowed.add(legend.highlight.stroke);
  everyStep((trace, step, index, layout) => {
    const svg = player.renderSvg(layout);
    for (const match of svg.matchAll(/(?:fill|stroke)="([^"]+)"/g)) {
      assert.ok(allowed.has(match[1]), trace.name + " step " + index + ": colour " + match[1]);
    }
  });
});

test("the legend swatches and the kinds in use render", () => {
  const used = player.kindsInUse(traces, legend);
  assert.ok(used.includes("TABLE_SLOT") && used.includes("LIST_NODE") && used.includes("TREE_BIN_HEAD"));
  assert.ok(used.includes("TREE_NODE_RED") && used.includes("TREE_NODE_BLACK"));
  assert.ok(!used.includes("OBJECT_HEADER"), "a byte-layout kind never appears in a trace");
  used.forEach((name) => assertWellFormed(player.swatch(legend.kinds[name], legend.highlight), name));
});

function step(trace, index) { return trace.steps[index]; }

test("captions are written from the fields of the step", () => {
  const sparse = traces[0];
  const resize = traces[1];
  const tree = traces[2];
  assert.equal(player.caption(step(sparse, 0), null, 12), "step 0 of 12 — new map; no table yet");
  assert.equal(player.caption(step(sparse, 9), step(sparse, 8).state, 12),
    "step 9 of 12 — put(37, v37) → null; slot 5: chain of 3");
  assert.equal(player.caption(step(sparse, 1), step(sparse, 0).state, 12),
    "step 1 of 12 — put(0, v0) → null; slot 0: one node");
  assert.equal(player.caption(step(sparse, 10), step(sparse, 9).state, 12),
    "step 10 of 12 — get(21) → v21; slot 5, visits 2 nodes");
  assert.equal(player.caption(step(sparse, 11), step(sparse, 10).state, 12),
    "step 11 of 12 — get(6) → null; slot 6 is empty");
  assert.equal(player.caption(step(sparse, 12), step(sparse, 11).state, 12),
    "step 12 of 12 — iterate: 9 keys in this order: 0, 2, 5, 21, 37, 7, 9, 12, 14");
  assert.equal(player.caption(step(resize, 12), step(resize, 11).state),
    "put(10, v10) → null; 11 slots changed");
  assert.equal(player.caption(step(tree, 12), step(tree, 11).state, 16),
    "step 12 of 16 — remove(0) → v0; slot 0: tree bin of 9");
  assert.equal(player.caption(step(tree, 15), step(tree, 14).state, 16),
    "step 15 of 16 — remove(192) → v192; slot 0: chain of 6");
  assert.equal(player.caption(step(tree, 11), step(tree, 10).state, 16),
    "step 11 of 16 — get(320) → v320; slot 0, visits 2 nodes");
});

test("a lookup in a map that has no table yet says so and names no slot", () => {
  const small = traces[3];
  assert.equal(small.name, "07-treeify-below-64");
  assert.equal(small.steps[1].op, "GET");
  assert.equal(player.caption(step(small, 1), step(small, 0).state, 12),
    "step 1 of 12 — get(1) → null; the table is not allocated yet; the lookup finds nothing");
  assert.ok(!/undefined/.test(player.caption(step(small, 1), step(small, 0).state)));
});

test("a lookup that misses inside a chain says so", () => {
  const miss = {index: 3, op: "GET", key: "9", value: null, result: "null", touchedSlots: [5],
    resized: false, path: ["5", "21", "37"], state: {length: 16, mappings: 3, slots: []}};
  assert.equal(player.caption(miss, null, 4), "step 3 of 4 — get(9) → null; slot 5, visits 3 nodes, no match");
});

test("the resize note names both lengths", () => {
  const resize = traces[1];
  assert.equal(player.resizeNote(step(resize, 1), step(resize, 0).state), "table allocated with 16 slots");
  assert.equal(player.resizeNote(step(resize, 12), step(resize, 11).state), "table grew from 16 to 32 slots");
  assert.equal(player.resizeNote(step(resize, 5), step(resize, 4).state), "");
  const small = traces[3];
  assert.equal(player.resizeNote(step(small, 10), step(small, 9).state), "table grew from 16 to 128 slots");
});

test("path badges number a lookup and an iteration", () => {
  assert.deepEqual(player.pathBadges(step(traces[0], 10)), {5: "1", 21: "2"});
  assert.deepEqual(player.pathBadges(step(traces[0], 11)), {});
  const iterate = player.pathBadges(step(traces[0], 12));
  assert.equal(Object.keys(iterate).length, 9);
  assert.equal(iterate["0"], "1");
  assert.equal(iterate["14"], "9");
  assert.deepEqual(player.pathBadges(step(traces[0], 3)), {});
});

test("changed nodes are the new ones, and the neighbours of a removed one", () => {
  const sparse = traces[0];
  assert.deepEqual(player.changedKeys(step(sparse, 9), step(sparse, 8).state), ["37"]);
  const resize = traces[1];
  assert.deepEqual(player.changedKeys(step(resize, 12), step(resize, 11).state).sort(),
    ["10", "16", "21", "25"]);
  const tree = traces[2];
  assert.deepEqual(player.changedKeys(step(tree, 12), step(tree, 11).state), [], "a tree bin outlines its slot only");
  const chain = {index: 4, op: "REMOVE", key: "21", touchedSlots: [5],
    state: {slots: [], length: 16}};
  chain.state.slots[5] = {kind: "LIST_NODE", chain: [{key: "5"}, {key: "37"}]};
  const before = {length: 16, slots: []};
  before.slots[5] = {kind: "LIST_NODE", chain: [{key: "5"}, {key: "21"}, {key: "37"}]};
  assert.deepEqual(player.changedKeys(chain, before), ["5", "37"]);
});

test("a step outlines its touched slot and its changed nodes and badges the path", () => {
  const layout = layoutOf(traces[0], 10);
  const outlined = layout.boxes.filter((placed) => placed.highlighted).map((placed) => placed.id).sort();
  assert.deepEqual(outlined, ["node-5-21", "node-5-5", "slot-5"]);
  const badges = layout.boxes.filter((placed) => placed.badge !== null).map((placed) => placed.id + "=" + placed.badge);
  assert.deepEqual(badges.sort(), ["node-5-21=2", "node-5-5=1"]);
  const svg = player.renderSvg(layout);
  assert.ok(svg.includes('stroke="' + legend.highlight.stroke + '" stroke-width="' + legend.highlight.strokeWidth));
});

test("the page and its sheet hold no colour literal", () => {
  ["player.js", "table.js", "player.css", "index.html"].forEach((file) => {
    const source = fs.readFileSync(path.join(directory, file), "utf8");
    const hits = source.match(/#[0-9a-fA-F]{3,8}\b/g);
    assert.equal(hits, null, file + " holds a colour literal: " + hits);
    assert.ok(!/\brgb\(|\bhsl\(/.test(source.replace(/rgba\([^)]*\)/g, "")), file + " holds a colour function");
  });
});

test("the page has no dark-mode branch and loads the four scripts and the sheet", () => {
  const sheet = fs.readFileSync(path.join(directory, "player.css"), "utf8");
  assert.ok(!sheet.includes("prefers-color-scheme"));
  const page = fs.readFileSync(path.join(directory, "index.html"), "utf8");
  ["legend.js", "traces.js", "table.js", "player.js", "player.css"].forEach((file) => assert.ok(page.includes(file), file));
  assert.ok(page.indexOf("legend.js") < page.indexOf("traces.js") && page.indexOf("traces.js") < page.indexOf("table.js")
    && page.indexOf("table.js") < page.indexOf("player.js"));
});

// ---------------------------------------------------------------- the live map

const table = require(path.join(directory, "table.js"));

test("the live trace has the shape of a recorded trace and says how its map was built", () => {
  const empty = table.createTable(null).steps();
  const trace = player.liveTrace(null, empty);
  assert.deepEqual(Object.keys(trace), ["name", "title", "description", "mapDescription", "capacityRequest", "steps"]);
  assert.equal(trace.name, "live");
  assert.equal(trace.title, "Your map");
  assert.equal(trace.mapDescription, "A default map.");
  assert.equal(trace.capacityRequest, null);
  assert.equal(player.liveTrace(32, empty).mapDescription, "A map built for 32 mappings.");
  assert.equal(player.liveTrace(0, empty).mapDescription, "A map built for 0 mappings.");
  assert.ok(trace.description.length > 0);
  assert.equal(player.liveOperations(trace), 0);
  const typed = table.createTable(32);
  typed.put(1);
  typed.get(1);
  assert.equal(player.liveOperations(player.liveTrace(32, typed.steps())), 2);
});

test("a live step renders and captions like a recorded one, in a map built for 32 mappings", () => {
  const typed = table.createTable(32);
  [0, 128, 256, 384, 512, 640, 768, 896, 1024].forEach((key) => typed.put(key));
  typed.get(512);
  typed.iterate();
  const trace = player.liveTrace(32, typed.steps());
  trace.steps.forEach((step, index) => {
    const previous = index > 0 ? trace.steps[index - 1].state : null;
    const svg = player.renderSvg(player.layoutState(step.state, legend, player.marksOf(step, previous)));
    assert.ok(svg.startsWith("<svg"), "step " + index);
    assert.ok(player.caption(step, previous, trace.steps.length - 1).length > 0);
  });
  assert.equal(trace.steps[9].state.slots[0].kind, "TREE_BIN_HEAD");
});

test("the buttons follow the key field: a key enables put, remove and get, iterate is always on", () => {
  const parse = table.parseKey;
  const blank = player.tryControls("", 0, parse);
  assert.deepEqual([blank.put, blank.remove, blank.get, blank.iterate], [true, true, true, false]);
  assert.equal(blank.error, "");
  const ok = player.tryControls(" 12 ", 3, parse);
  assert.deepEqual([ok.put, ok.remove, ok.get, ok.iterate], [false, false, false, false]);
  assert.equal(ok.key, 12);
  assert.equal(ok.error, "");
  const bad = player.tryControls("1.5", 3, parse);
  assert.deepEqual([bad.put, bad.remove, bad.get, bad.iterate], [true, true, true, false]);
  assert.equal(bad.key, null);
  assert.match(bad.error, /whole number/);
  assert.match(player.tryControls("2147483648", 0, parse).error, /32-bit integer/);
});

test("after the step limit every button is disabled and the error line says the map is full", () => {
  assert.equal(player.LIVE_STEP_LIMIT, 200);
  const before = player.tryControls("5", player.LIVE_STEP_LIMIT - 1, table.parseKey);
  assert.equal(before.put, false);
  assert.equal(before.error, "");
  const full = player.tryControls("5", player.LIVE_STEP_LIMIT, table.parseKey);
  assert.deepEqual([full.put, full.remove, full.get, full.iterate], [true, true, true, true]);
  assert.match(full.error, /map is full for this page/);
  assert.match(full.error, /200/);
  const typed = table.createTable(null);
  for (let key = 0; key < player.LIVE_STEP_LIMIT; key += 1) { typed.put(key); }
  assert.equal(player.liveOperations(player.liveTrace(null, typed.steps())), player.LIVE_STEP_LIMIT);
  const trace = player.liveTrace(null, typed.steps());
  const last = trace.steps[trace.steps.length - 1];
  assert.ok(player.renderSvg(player.layoutState(last.state, legend, player.marksOf(last, trace.steps[199].state)))
    .startsWith("<svg"));
});

test("the legend lists every kind a live map can produce, whatever the traces hold", () => {
  const names = player.kindsInUse([], legend);
  player.LIVE_KINDS.forEach((kind) => assert.ok(names.includes(kind), kind));
  assert.deepEqual(player.LIVE_KINDS.slice().sort(), ["EMPTY_SLOT", "LIST_NODE", "TREE_BIN_HEAD", "TREE_NODE_BLACK",
    "TREE_NODE_RED"]);
  names.forEach((kind) => assert.ok(player.kindsInUse(traces, legend).includes(kind), kind));
});

test("an address aid ?live= types a sequence, and refuses what it cannot read", () => {
  const parse = (text) => player.parseLiveScript(text, table.parseKey, table.parseCapacity);
  assert.deepEqual(parse("new:32,put:0,put:-64,get:0,remove:0,iterate").actions.map((a) => a.op),
    ["new", "put", "put", "get", "remove", "iterate"]);
  assert.equal(parse("new:32,put:-64").actions[1].key, -64);
  assert.equal(parse("new:32").actions[0].capacity, 32);
  assert.equal(parse("new").actions[0].capacity, null);
  assert.deepEqual(parse("").actions, []);
  assert.match(parse("put:1.5").error, /whole number/);
  assert.match(parse("put").error, /whole number/);
  assert.match(parse("new:500").error, /too large/);
  assert.match(parse("jump:3").error, /Unknown step "jump:3"/);
});
