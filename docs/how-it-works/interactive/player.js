// The interactive table player: draws the table of a real map, one recorded step at a time.
// Inputs: window.J4WORK_LEGEND (legend.js) and window.J4WORK_TRACES (traces.js), both generated from the real
// classes, and window.J4WORK_TABLE (table.js), the simulated map that the keys typed on the page are put to.
// Every colour, shape and size comes from the legend; this file holds none. The functions up to main() are pure and
// are exported for test/player.test.js; main() is the only code that touches the page.
(function () {
  "use strict";

  /** Sizes in drawing units. The slot column sits at the left, the bin of a slot to its right. */
  const LAYOUT = Object.freeze({
    margin: 20,
    slotWidth: 64,
    slotHeight: 30,
    slotToBin: 36,
    nodeWidth: 76,
    nodeHeight: 54,
    nodeGap: 28,
    treePitch: 86,
    levelGap: 14,
    rowGap: 8,
    headWidth: 96,
    headHeight: 30,
    headToTree: 28,
    flagWidth: 120,
    flagHeight: 30,
    smallText: 10,
    lineSpacing: 14,
    badgeRadius: 9,
    arrowLength: 9,
    arrowHalfWidth: 4,
    emptyNoteHeight: 40,
    collapseOver: 3
  });

  const CHAR_WIDTH_RATIO = 0.61;
  const MAX_LISTED_KEYS = 14;

  function escapeText(text) {
    return String(text).replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;");
  }

  function textWidth(text, size) {
    return Math.ceil(String(text).length * size * CHAR_WIDTH_RATIO);
  }

  // ---------------------------------------------------------------- what a step means

  function keysOfSlot(state, index) {
    const slot = state ? state.slots[index] : undefined;
    return slot ? slot.chain.map(function (node) { return node.key; }) : [];
  }

  /** The numbered badges of a step: the nodes a lookup visits (a get) or the order of an iteration, as {key: label}. */
  function pathBadges(step) {
    const badges = {};
    if (step.op === "GET" || step.op === "ITERATE") {
      step.path.forEach(function (key, position) { badges[key] = String(position + 1); });
    }
    return badges;
  }

  /**
 * The keys of the nodes a put or remove changed: new in their slot, or (in a chain) next to the removed node. The list
 * order of a tree bin says nothing about the tree, so a removal from a tree bin outlines the slot only.
 */
  function changedKeys(step, previousState) {
    const changed = [];
    step.touchedSlots.forEach(function (index) {
      const before = keysOfSlot(previousState, index);
      const after = keysOfSlot(step.state, index);
      if (step.op === "PUT") {
        after.forEach(function (key) { if (before.indexOf(key) < 0) { changed.push(key); } });
      } else if (step.op === "REMOVE" && previousState.slots[index].kind === "LIST_NODE") {
        const position = before.indexOf(step.key);
        [position - 1, position + 1].forEach(function (neighbour) {
          const key = before[neighbour];
          if (position >= 0 && key !== undefined && after.indexOf(key) >= 0) { changed.push(key); }
        });
      }
    });
    return changed;
  }

  /** What layoutState needs to know about a step: the slots to outline, the nodes to outline, the badges. */
  function marksOf(step, previousState) {
    const badges = pathBadges(step);
    return {
      touched: step.touchedSlots.slice(),
      highlightKeys: changedKeys(step, previousState).concat(Object.keys(badges)),
      badges: badges
    };
  }

  function binSummary(slot) {
    if (slot.kind === "EMPTY_SLOT") { return "empty"; }
    if (slot.kind === "TREE_BIN_HEAD") { return "tree bin of " + slot.chain.length; }
    if (slot.kind === "LIST_NODE") {
      return slot.chain.length === 1 ? "one node" : "chain of " + slot.chain.length;
    }
    return slot.kind === "FORWARDING_NODE" ? "forwarding node" : "reservation node";
  }

  function touchedSummary(step) {
    if (step.touchedSlots.length === 1) {
      return "slot " + step.touchedSlots[0] + ": " + binSummary(step.state.slots[step.touchedSlots[0]]);
    }
    return step.touchedSlots.length + " slots changed";
  }

  /** The one-line note for a step that changed the table length, or the empty string. */
  function resizeNote(step, previousState) {
    if (!step.resized) { return ""; }
    const before = previousState ? previousState.length : 0;
    if (before === 0) { return "table allocated with " + step.state.length + " slots"; }
    return "table grew from " + before + " to " + step.state.length + " slots";
  }

  /** The caption of a step, written from its fields; with a total it starts "step 7 of 14 — ". */
  function caption(step, previousState, total) {
    const prefix = total === undefined ? "" : "step " + step.index + " of " + total + " — ";
    if (step.op === "NEW") { return prefix + "new map; no table yet"; }
    if (step.op === "PUT") {
      return prefix + "put(" + step.key + ", " + step.value + ") → " + step.result + "; "
        + touchedSummary(step);
    }
    if (step.op === "REMOVE") {
      return prefix + "remove(" + step.key + ") → " + step.result + "; " + touchedSummary(step);
    }
    if (step.op === "GET" && step.state.length === 0) {
      return prefix + "get(" + step.key + ") → " + step.result + "; the table is not allocated yet; the lookup finds "
        + "nothing";
    }
    if (step.op === "GET") {
      const slot = step.touchedSlots[0];
      const walked = step.path.length === 0 ? "slot " + slot + " is empty"
        : "slot " + slot + ", visits " + step.path.length + (step.path.length === 1 ? " node" : " nodes")
          + (step.result === "null" ? ", no match" : "");
      return prefix + "get(" + step.key + ") → " + step.result + "; " + walked;
    }
    const listed = step.path.slice(0, MAX_LISTED_KEYS).join(", ") + (step.path.length > MAX_LISTED_KEYS ? ", ..." : "");
    return prefix + "iterate: " + step.path.length + " keys in this order: " + listed;
  }

  // ---------------------------------------------------------------- the live map (typed keys)

  /** The name of the live trace; the address of the page is not written for it. */
  const LIVE_NAME = "live";

  /** Operations a live map accepts before the page stops, so that it stays quick to draw. */
  const LIVE_STEP_LIMIT = 200;

  /** Every kind a live map can produce, so that the legend does not change as the reader types. */
  const LIVE_KINDS = ["LIST_NODE", "TREE_NODE_RED", "TREE_NODE_BLACK", "TREE_BIN_HEAD", "EMPTY_SLOT"];

  const LIVE_DESCRIPTION = "A map that this page simulates while you type, with a port of the bin rules of the real "
    + "map; a test replays every recorded scenario through the port and compares every step.";

  function liveMapDescription(capacityRequest) {
    return capacityRequest === null ? "A default map." : "A map built for " + capacityRequest + " mappings.";
  }

  /** The live trace for the steps of a simulated map, in the shape of a recorded trace. */
  function liveTrace(capacityRequest, steps) {
    return {name: LIVE_NAME, title: "Your map", description: LIVE_DESCRIPTION,
      mapDescription: liveMapDescription(capacityRequest), capacityRequest: capacityRequest, steps: steps};
  }

  function liveOperations(trace) { return trace.steps.length - 1; }

  /**
   * What the Try-it buttons do for the text in the key field after `operations` live operations: whether each is
   * disabled, the key to use, and the line to show (a parse message while the field holds something else than a key,
   * the full message once the limit is reached).
   */
  function tryControls(keyText, operations, parseKey) {
    if (operations >= LIVE_STEP_LIMIT) {
      return {key: null, put: true, remove: true, get: true, iterate: true,
        error: "The map is full for this page: it keeps at most " + LIVE_STEP_LIMIT
          + " steps. Press New map to start again."};
    }
    const parsed = parseKey(keyText);
    const blank = String(keyText).trim() === "";
    const usable = parsed.error === undefined;
    return {key: usable ? parsed.key : null, put: !usable, remove: !usable, get: !usable, iterate: false,
      error: usable || blank ? "" : parsed.error};
  }

  /** A typed sequence such as "new:32,put:0,get:0,iterate" (the ?live= address aid): {actions} or {error}. */
  function parseLiveScript(text, parseKey, parseCapacity) {
    const actions = [];
    for (const token of String(text).split(",").filter(Boolean)) {
      const [op, argument = ""] = token.trim().split(":");
      const parsed = op === "new" ? parseCapacity(argument) : (op === "iterate" ? {} : parseKey(argument));
      if (parsed.error || ["new", "put", "remove", "get", "iterate"].indexOf(op) < 0) {
        return {error: parsed.error || 'Unknown step "' + token + '": use new:N, put:K, remove:K, get:K or iterate.'};
      }
      actions.push({op: op, key: parsed.key, capacity: parsed.capacity});
    }
    return {actions: actions};
  }

  // ---------------------------------------------------------------- layout

  function box(id, role, kind, x, y, width, height, textLines, extra) {
    return Object.assign({
      id: id, role: role, kind: kind, x: x, y: y, width: width, height: height, lines: textLines,
      highlighted: false, badge: null
    }, extra);
  }

  function nodeLines(node, legend) {
    return [
      {text: node.key, size: legend.fontSize},
      {text: node.value, size: legend.fontSize},
      {text: "hash " + node.hash, size: LAYOUT.smallText}
    ];
  }

  function nodeBox(slot, node, left, top, legend, mark, extra) {
    const result = box("node-" + slot.index + "-" + node.key, "node", node.kind, left, top, LAYOUT.nodeWidth,
      LAYOUT.nodeHeight, nodeLines(node, legend), Object.assign({slot: slot.index, key: node.key}, extra));
    result.highlighted = mark.highlighted.has(node.key);
    result.badge = Object.prototype.hasOwnProperty.call(mark.badges, node.key) ? mark.badges[node.key] : null;
    return result;
  }

  function centreX(item) { return item.x + item.width / 2; }

  function placeChain(slot, binX, rowTop, legend, mark) {
    const boxes = [];
    const lines = [];
    const centreY = rowTop + LAYOUT.nodeHeight / 2;
    slot.chain.forEach(function (node, position) {
      const left = binX + position * (LAYOUT.nodeWidth + LAYOUT.nodeGap);
      const placed = nodeBox(slot, node, left, rowTop, legend, mark, {bin: "chain"});
      if (position > 0) {
        const previous = boxes[position - 1];
        lines.push({kind: "NEXT_LINK", arrow: true, x1: previous.x + previous.width, y1: centreY, x2: left,
          y2: centreY});
      }
      boxes.push(placed);
    });
    return {height: LAYOUT.nodeHeight, centreOffset: LAYOUT.nodeHeight / 2, boxes: boxes, lines: lines};
  }

  /** Places the nodes of a tree: leaves left to right, a parent centred over its children. */
  function placeTree(root, pitch) {
    const placements = [];
    let leaves = 0;
    function walk(node, depth, parent) {
      const children = [node.left, node.right].filter(function (child) { return child; });
      const entry = {node: node, depth: depth, parent: parent, x: 0};
      placements.push(entry);
      if (children.length === 0) {
        entry.x = (leaves + 0.5) * pitch;
        leaves += 1;
      } else {
        const xs = children.map(function (child) { return walk(child, depth + 1, entry); });
        entry.x = (xs[0] + xs[xs.length - 1]) / 2;
      }
      return entry.x;
    }
    walk(root, 0, null);
    return placements;
  }

  function placeTreeBin(slot, binX, rowTop, legend, mark) {
    const centreY = rowTop + LAYOUT.nodeHeight / 2;
    const head = box("head-" + slot.index, "head", "TREE_BIN_HEAD", binX, centreY - LAYOUT.headHeight / 2,
      LAYOUT.headWidth, LAYOUT.headHeight, [{text: "TreeBin", size: legend.fontSize}], {slot: slot.index});
    const boxes = [head];
    const lines = [];
    const treeLeft = binX + LAYOUT.headWidth + LAYOUT.headToTree;
    const placements = placeTree(slot.tree, LAYOUT.treePitch);
    let depthCount = 0;
    const byNode = new Map();
    placements.forEach(function (entry) {
      depthCount = Math.max(depthCount, entry.depth + 1);
      const left = Math.round(treeLeft + entry.x - LAYOUT.nodeWidth / 2);
      const top = rowTop + entry.depth * (LAYOUT.nodeHeight + LAYOUT.levelGap);
      const placed = nodeBox(slot, entry.node, left, top, legend, mark,
        {bin: "tree", parentId: entry.parent ? byNode.get(entry.parent).id : null});
      byNode.set(entry, placed);
      boxes.push(placed);
      if (entry.parent) {
        const parent = byNode.get(entry.parent);
        lines.push({kind: "TREE_LINK", arrow: false, x1: centreX(parent), y1: parent.y + parent.height,
          x2: centreX(placed), y2: top});
      } else {
        lines.push({kind: "TREE_LINK", arrow: false, x1: head.x + head.width, y1: centreY, x2: left, y2: centreY});
      }
    });
    return {
      height: depthCount * LAYOUT.nodeHeight + (depthCount - 1) * LAYOUT.levelGap,
      centreOffset: LAYOUT.nodeHeight / 2, boxes: boxes, lines: lines
    };
  }

  function placeFlag(slot, binX, rowTop, legend) {
    const isForwarding = slot.kind === "FORWARDING_NODE";
    const label = isForwarding ? "next table " + slot.forwardedLength : "reserved";
    const flag = box("flag-" + slot.index, "flag", slot.kind, binX, rowTop, LAYOUT.flagWidth, LAYOUT.flagHeight,
      [{text: label, size: legend.fontSize}], {slot: slot.index});
    return {height: LAYOUT.flagHeight, centreOffset: LAYOUT.flagHeight / 2, boxes: [flag], lines: []};
  }

  function placeBin(slot, binX, rowTop, legend, mark) {
    if (slot.kind === "EMPTY_SLOT") {
      return {height: LAYOUT.slotHeight, centreOffset: LAYOUT.slotHeight / 2, boxes: [], lines: []};
    }
    if (slot.kind === "LIST_NODE") { return placeChain(slot, binX, rowTop, legend, mark); }
    if (slot.kind === "TREE_BIN_HEAD") { return placeTreeBin(slot, binX, rowTop, legend, mark); }
    return placeFlag(slot, binX, rowTop, legend);
  }

  /** The index after the run of empty slots that starts at from; a touched slot ends a run. */
  function endOfEmptyRun(slots, from, touched) {
    let end = from;
    while (end < slots.length && slots[end].kind === "EMPTY_SLOT" && !touched.has(slots[end].index)) {
      end += 1;
    }
    return end;
  }

  /**
   * Lays the table of a state out as plain data: {width, height, boxes, lines, texts, legend}. A box is
   * {id, role, kind, x, y, width, height, lines, highlighted, badge}; a line is {kind, arrow, x1, y1, x2, y2}.
   * A run of more than LAYOUT.collapseOver untouched empty slots is one dashed box labelled first\u2026last.
   * marks is {touched: [slot index], highlightKeys: [key], badges: {key: label}}.
   */
  function layoutState(state, legend, marks) {
    const given = marks || {};
    const mark = {
      touched: new Set(given.touched || []),
      highlighted: new Set(given.highlightKeys || []),
      badges: given.badges || {}
    };
    const boxes = [];
    const lines = [];
    const texts = [];
    const binX = LAYOUT.margin + LAYOUT.slotWidth + LAYOUT.slotToBin;
    let rowTop = LAYOUT.margin;
    if (state.slots.length === 0) {
      texts.push({x: LAYOUT.margin, y: rowTop + LAYOUT.emptyNoteHeight / 2, size: legend.fontSize,
        text: "no table yet: it is allocated by the first put", anchor: "start"});
      rowTop += LAYOUT.emptyNoteHeight;
    }
    const slots = state.slots;
    let index = 0;
    while (index < slots.length) {
      const runEnd = endOfEmptyRun(slots, index, mark.touched);
      if (runEnd - index > LAYOUT.collapseOver) {
        const label = index + "\u2026" + (runEnd - 1);
        boxes.push(box("slots-" + index + "-" + (runEnd - 1), "slot", "EMPTY_SLOT", LAYOUT.margin, rowTop,
          LAYOUT.slotWidth, LAYOUT.slotHeight, [{text: label, size: legend.fontSize}],
          {slot: index, lastSlot: runEnd - 1}));
        rowTop += LAYOUT.slotHeight + LAYOUT.rowGap;
        index = runEnd;
        continue;
      }
      const slot = slots[index];
      const bin = placeBin(slot, binX, rowTop, legend, mark);
      const centreY = rowTop + bin.centreOffset;
      const slotBox = box("slot-" + slot.index, "slot", slot.kind === "EMPTY_SLOT" ? "EMPTY_SLOT" : "TABLE_SLOT",
        LAYOUT.margin, centreY - LAYOUT.slotHeight / 2, LAYOUT.slotWidth, LAYOUT.slotHeight,
        [{text: String(slot.index), size: legend.fontSize}], {slot: slot.index});
      slotBox.highlighted = mark.touched.has(slot.index);
      boxes.push(slotBox);
      if (bin.boxes.length > 0) {
        lines.push({kind: "NEXT_LINK", arrow: true, x1: slotBox.x + slotBox.width, y1: centreY, x2: binX,
          y2: centreY});
      }
      bin.boxes.forEach(function (placed) { boxes.push(placed); });
      bin.lines.forEach(function (line) { lines.push(line); });
      rowTop += bin.height + LAYOUT.rowGap;
      index += 1;
    }
    let right = 0;
    boxes.forEach(function (placed) { right = Math.max(right, placed.x + placed.width); });
    return {
      width: Math.max(legend.width, right + LAYOUT.margin),
      height: rowTop - LAYOUT.rowGap + LAYOUT.margin,
      boxes: boxes, lines: lines, texts: texts, legend: legend
    };
  }

  // ---------------------------------------------------------------- svg

  function round(value) { return Math.round(value); }

  function paintAttributes(entry, highlighted, highlight) {
    const stroke = highlighted ? highlight.stroke : entry.stroke;
    const width = highlighted ? highlight.strokeWidth : entry.strokeWidth;
    const dash = entry.dash ? ' stroke-dasharray="' + escapeText(entry.dash) + '"' : "";
    return ' fill="' + entry.fill + '" stroke="' + stroke + '" stroke-width="' + width + '"' + dash;
  }

  /** The SVG element of a shape of the legend, inside the box with the given corner and size. */
  function shapeElement(entry, x, y, width, height, highlighted, highlight) {
    const paint = paintAttributes(entry, highlighted, highlight);
    const right = x + width;
    const bottom = y + height;
    const middleX = x + width / 2;
    const middleY = y + height / 2;
    const inset = height / 2;
    let points = null;
    if (entry.shape === "RECTANGLE") {
      return '<rect x="' + x + '" y="' + y + '" width="' + width + '" height="' + height + '"' + paint + "/>";
    }
    if (entry.shape === "ROUNDED") {
      return '<rect x="' + x + '" y="' + y + '" width="' + width + '" height="' + height + '" rx="8"' + paint + "/>";
    }
    if (entry.shape === "ELLIPSE" || entry.shape === "CIRCLE") {
      return '<ellipse cx="' + round(middleX) + '" cy="' + round(middleY) + '" rx="' + round(width / 2)
        + '" ry="' + round(height / 2) + '"' + paint + "/>";
    }
    if (entry.shape === "HEXAGON") {
      points = [x + inset, y, right - inset, y, right, middleY, right - inset, bottom, x + inset, bottom, x,
        middleY];
    } else if (entry.shape === "DIAMOND") {
      points = [middleX, y, right, middleY, middleX, bottom, x, middleY];
    } else if (entry.shape === "TAG") {
      points = [x, y, right - inset, y, right, middleY, right - inset, bottom, x, bottom];
    } else {
      throw new Error("shape " + entry.shape + " has no outline");
    }
    const pairs = [];
    for (let index = 0; index < points.length; index += 2) {
      pairs.push(round(points[index]) + "," + round(points[index + 1]));
    }
    return '<polygon points="' + pairs.join(" ") + '"' + paint + "/>";
  }

  function lineElement(line, legend) {
    const edge = legend.kinds[line.kind];
    const dash = edge.dash ? ' stroke-dasharray="' + escapeText(edge.dash) + '"' : "";
    let toX = line.x2;
    let toY = line.y2;
    let head = "";
    if (line.arrow) {
      const deltaX = line.x2 - line.x1;
      const deltaY = line.y2 - line.y1;
      const length = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
      const unitX = deltaX / length;
      const unitY = deltaY / length;
      toX = round(line.x2 - unitX * LAYOUT.arrowLength);
      toY = round(line.y2 - unitY * LAYOUT.arrowLength);
      const sideX = round(-unitY * LAYOUT.arrowHalfWidth);
      const sideY = round(unitX * LAYOUT.arrowHalfWidth);
      head = '<polygon points="' + line.x2 + "," + line.y2 + " " + (toX + sideX) + "," + (toY + sideY) + " "
        + (toX - sideX) + "," + (toY - sideY) + '" fill="' + edge.fill + '"/>';
    }
    return '<line x1="' + round(line.x1) + '" y1="' + round(line.y1) + '" x2="' + round(toX) + '" y2="' + round(toY)
      + '" stroke="' + edge.fill + '" stroke-width="' + edge.strokeWidth + '"' + dash + "/>" + head;
  }

  function textElement(x, y, text, size, colour, anchor) {
    return '<text x="' + round(x) + '" y="' + round(y) + '" font-size="' + size + '" text-anchor="' + anchor
      + '" dominant-baseline="central" fill="' + colour + '">' + escapeText(text) + "</text>";
  }

  function boxElements(placed, legend) {
    const entry = legend.kinds[placed.kind];
    const parts = ["<g><title>" + escapeText(placed.id) + "</title>"];
    parts.push(shapeElement(entry, placed.x, placed.y, placed.width, placed.height, placed.highlighted,
      legend.highlight));
    const count = placed.lines.length;
    placed.lines.forEach(function (textLine, position) {
      const y = placed.y + placed.height / 2 + (position - (count - 1) / 2) * LAYOUT.lineSpacing;
      parts.push(textElement(placed.x + placed.width / 2, y, textLine.text, textLine.size, entry.text, "middle"));
    });
    parts.push("</g>");
    return parts.join("\n");
  }

  function badgeElement(placed, legend) {
    return '<g><circle cx="' + placed.x + '" cy="' + placed.y + '" r="' + LAYOUT.badgeRadius + '" fill="'
      + legend.highlight.stroke + '"/>' + textElement(placed.x, placed.y, placed.badge, LAYOUT.smallText,
        legend.lightText, "middle") + "</g>";
  }

  /** The drawing of a layout as an SVG document string. */
  function renderSvg(layout) {
    const legend = layout.legend;
    const parts = ['<svg xmlns="http://www.w3.org/2000/svg" width="' + layout.width + '" height="' + layout.height
      + '" viewBox="0 0 ' + layout.width + " " + layout.height + '" font-family="monospace" font-size="'
      + legend.fontSize + '" role="img">', "<title>The table of the map at this step</title>",
    '<rect width="' + layout.width + '" height="' + layout.height + '" fill="white"/>'];
    layout.lines.forEach(function (line) { parts.push(lineElement(line, legend)); });
    layout.boxes.forEach(function (placed) { parts.push(boxElements(placed, legend)); });
    layout.boxes.forEach(function (placed) {
      if (placed.badge !== null) { parts.push(badgeElement(placed, legend)); }
    });
    layout.texts.forEach(function (note) {
      parts.push(textElement(note.x, note.y, note.text, note.size, legend.text, note.anchor));
    });
    parts.push("</svg>");
    return parts.join("\n") + "\n";
  }

  // ---------------------------------------------------------------- legend

  /**
   * The kinds the traces draw and a live map can produce, in the order of the legend: slots, nodes, control nodes,
   * links.
   */
  function kindsInUse(traces, legend) {
    const used = new Set(["TABLE_SLOT"].concat(LIVE_KINDS));
    function addNode(node) {
      if (!node) { return; }
      used.add(node.kind);
      if (node.left || node.right) { used.add("TREE_LINK"); }
      addNode(node.left);
      addNode(node.right);
    }
    traces.forEach(function (trace) {
      trace.steps.forEach(function (step) {
        step.state.slots.forEach(function (slot) {
          used.add(slot.kind);
          if (slot.kind !== "EMPTY_SLOT") { used.add("NEXT_LINK"); }
          slot.chain.forEach(addNode);
          addNode(slot.tree);
        });
      });
    });
    return Object.keys(legend.kinds).filter(function (name) {
      return used.has(name);
    });
  }

  /** A small SVG swatch of one kind of the legend. */
  function swatch(entry, highlight) {
    const width = 44;
    const height = 24;
    let inner;
    if (entry.shape === "LINE") {
      const dash = entry.dash ? ' stroke-dasharray="' + escapeText(entry.dash) + '"' : "";
      inner = '<line x1="2" y1="12" x2="42" y2="12" stroke="' + entry.fill + '" stroke-width="' + entry.strokeWidth
        + '"' + dash + "/>";
    } else {
      inner = shapeElement(entry, 2, 2, width - 4, height - 4, false, highlight);
    }
    return '<svg xmlns="http://www.w3.org/2000/svg" width="' + width + '" height="' + height + '" viewBox="0 0 '
      + width + " " + height + '" aria-hidden="true">' + inner + "</svg>";
  }

  // ---------------------------------------------------------------- the page

  function main() {
    const legend = window.J4WORK_LEGEND;
    const simulation = window.J4WORK_TABLE;
    const traces = window.J4WORK_TRACES.slice();
    const select = document.getElementById("scenario");
    const slider = document.getElementById("slider");
    const keyField = document.getElementById("key");
    const capacityField = document.getElementById("capacity");
    const errorLine = document.getElementById("error");
    const view = {trace: 0, step: 0};
    // the live map: its simulation is created on first use (or by New map) and its trace is the last option
    const live = {table: null, index: traces.length};
    traces.push(liveTrace(null, simulation.createTable(null).steps()));

    function currentTrace() { return traces[view.trace]; }

    function updateTryControls() {
      const controls = tryControls(keyField.value, liveOperations(traces[live.index]), simulation.parseKey);
      ["put", "remove", "get", "iterate"].forEach(function (name) {
        document.getElementById(name).disabled = controls[name];
      });
      return controls;
    }

    function showError(message) { errorLine.textContent = message; }

    function render() {
      const trace = currentTrace();
      const step = trace.steps[view.step];
      const previous = view.step > 0 ? trace.steps[view.step - 1].state : null;
      const total = trace.steps.length - 1;
      const text = caption(step, previous, total);
      document.getElementById("caption").textContent = text;
      document.getElementById("note").textContent = resizeNote(step, previous);
      const layout = layoutState(step.state, legend, marksOf(step, previous));
      const drawing = document.getElementById("drawing");
      drawing.innerHTML = renderSvg(layout);
      drawing.firstElementChild.setAttribute("aria-label", text);
      slider.max = String(total);
      slider.value = String(view.step);
      document.getElementById("first").disabled = view.step === 0;
      document.getElementById("previous").disabled = view.step === 0;
      document.getElementById("next").disabled = view.step === total;
      document.getElementById("last").disabled = view.step === total;
      document.getElementById("description").textContent = trace.description;
      document.getElementById("mapDescription").textContent = trace.mapDescription;
      try {
        // a typed map has nothing to link to: the address then names no scenario
        history.replaceState(null, "", trace.name === LIVE_NAME ? location.pathname + location.search
          : "#" + trace.name + "/" + view.step);
      } catch (ignored) {
        // a page opened where the history may not be rewritten still works
      }
    }

    function go(step) {
      view.step = Math.max(0, Math.min(currentTrace().steps.length - 1, step));
      render();
    }

    function chooseTrace(index) {
      view.trace = index;
      select.value = String(index);
      go(0);
    }

    /** Replaces the live map by a new one built for `capacity` mappings (null: the default map). */
    function startLive(capacity) {
      live.table = simulation.createTable(capacity);
      traces[live.index] = liveTrace(capacity, live.table.steps());
    }

    /** Creates the live map for the capacity field the first time a key is typed; a bad field is shown instead. */
    function firstUse() {
      const parsed = simulation.parseCapacity(capacityField.value);
      showError(parsed.error || "");
      if (!parsed.error) { startLive(parsed.capacity); }
    }

    /** Performs one typed action on the live map, selects it and shows its last step. */
    function act(action) {
      if (action.op === "new") {
        startLive(action.capacity);
      } else {
        if (live.table === null) { firstUse(); }
        if (live.table === null) { return; }
        live.table[action.op](action.key);
        traces[live.index] = liveTrace(traces[live.index].capacityRequest, live.table.steps());
      }
      view.trace = live.index;
      select.value = String(live.index);
      go(traces[live.index].steps.length - 1);
      updateTryControls();
    }

    function tryAction(op) {
      const controls = updateTryControls();
      showError(controls.error);
      if (!controls[op]) { act({op: op, key: controls.key}); }
    }

    function tryNewMap() {
      const parsed = simulation.parseCapacity(capacityField.value);
      showError(parsed.error || "");
      if (!parsed.error) { act({op: "new", capacity: parsed.capacity}); }
    }

    document.documentElement.style.setProperty("--text", legend.text);
    document.documentElement.style.setProperty("--font-size", legend.fontSize + "px");
    traces.forEach(function (trace, index) {
      const option = document.createElement("option");
      option.value = String(index);
      option.textContent = trace.title;
      select.appendChild(option);
    });
    select.addEventListener("change", function () { chooseTrace(Number(select.value)); });
    document.getElementById("first").addEventListener("click", function () { go(0); });
    document.getElementById("previous").addEventListener("click", function () { go(view.step - 1); });
    document.getElementById("next").addEventListener("click", function () { go(view.step + 1); });
    document.getElementById("last").addEventListener("click", function () { go(currentTrace().steps.length - 1); });
    slider.addEventListener("input", function () { go(Number(slider.value)); });
    ["put", "remove", "get", "iterate"].forEach(function (name) {
      document.getElementById(name).addEventListener("click", function () { tryAction(name); });
    });
    document.getElementById("newmap").addEventListener("click", tryNewMap);
    keyField.addEventListener("input", function () { showError(updateTryControls().error); });
    keyField.addEventListener("keydown", function (event) { if (event.key === "Enter") { tryAction("put"); } });
    capacityField.addEventListener("keydown", function (event) { if (event.key === "Enter") { tryNewMap(); } });
    document.addEventListener("keydown", function (event) {
      const typing = event.target.tagName === "INPUT" && event.target.type !== "range";
      if (event.target === select || typing || event.altKey || event.ctrlKey || event.metaKey) { return; }
      const moves = {ArrowLeft: view.step - 1, ArrowRight: view.step + 1, Home: 0,
        End: currentTrace().steps.length - 1};
      if (Object.prototype.hasOwnProperty.call(moves, event.key)) {
        event.preventDefault();
        go(moves[event.key]);
      }
    });

    const list = document.getElementById("legend");
    kindsInUse(traces, legend).forEach(function (name) {
      const item = document.createElement("li");
      item.innerHTML = swatch(legend.kinds[name], legend.highlight) + "<span>" + escapeText(legend.kinds[name].label)
        + "</span>";
      list.appendChild(item);
    });
    const outline = document.createElement("li");
    outline.innerHTML = '<svg xmlns="http://www.w3.org/2000/svg" width="44" height="24" viewBox="0 0 44 24" '
      + 'aria-hidden="true"><rect x="3" y="3" width="38" height="18" fill="white" stroke="' + legend.highlight.stroke
      + '" stroke-width="' + legend.highlight.strokeWidth + '"/></svg><span>touched or changed by this step</span>';
    list.appendChild(outline);
    const badge = document.createElement("li");
    badge.innerHTML = '<svg xmlns="http://www.w3.org/2000/svg" width="44" height="24" viewBox="0 0 44 24" '
      + 'aria-hidden="true"><circle cx="22" cy="12" r="' + LAYOUT.badgeRadius + '" fill="' + legend.highlight.stroke
      + '"/>' + textElement(22, 12, "1", LAYOUT.smallText, legend.lightText, "middle")
      + "</svg><span>order of a lookup or of an iteration</span>";
    list.appendChild(badge);

    const wanted = decodeURIComponent(location.hash.replace(/^#/, "")).split("/");
    const found = traces.findIndex(function (trace) { return trace.name === wanted[0]; });
    chooseTrace(found >= 0 ? found : 0);
    if (found >= 0 && /^\d+$/.test(wanted[1] || "")) { go(Number(wanted[1])); }
    updateTryControls();
    // ?live=new:32,put:0,put:64 types that sequence on load, so that a typed map can be linked
    const script = new URLSearchParams(location.search).get("live");
    const typed = parseLiveScript(script === null ? "" : script, simulation.parseKey, simulation.parseCapacity);
    showError(typed.error || "");
    (typed.actions || []).forEach(act);
  }

  if (typeof module !== "undefined" && module.exports) {
    module.exports = {LAYOUT: LAYOUT, layoutState: layoutState, renderSvg: renderSvg, caption: caption,
      pathBadges: pathBadges, changedKeys: changedKeys, marksOf: marksOf, resizeNote: resizeNote,
      kindsInUse: kindsInUse, swatch: swatch, textWidth: textWidth, LIVE_STEP_LIMIT: LIVE_STEP_LIMIT,
      LIVE_NAME: LIVE_NAME, LIVE_KINDS: LIVE_KINDS, liveTrace: liveTrace, liveMapDescription: liveMapDescription,
      liveOperations: liveOperations, tryControls: tryControls, parseLiveScript: parseLiveScript};
  }
  if (typeof document !== "undefined") {
    if (document.readyState === "loading") {
      document.addEventListener("DOMContentLoaded", main);
    } else {
      main();
    }
  }
})();
