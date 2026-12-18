# The interactive player

Up: [how it works](../README.md).

The player is a single static page, [index.html](index.html), that steps through a real `ObjectObjectConcurrentHashMap`
one operation at a time and draws the table after each one: the slots, the chain or tree bin of each slot, and what the
step touched. Every state of a recorded scenario was read from a map of `j4work-collections` by the same reader that
draws the state figures of the chapters. A map you drive by typing keys is simulated by the page; see "Typing your own
keys".

## Opening it

Double-click `index.html` in a checkout, or serve the directory with any static file server. There is no build step, no
package and no network access: the page loads four scripts and one stylesheet that sit next to it. The page is always
white with dark text, whatever the theme of the browser, so it looks the same everywhere. Pick a scenario, then step
with the buttons, the slider or the keyboard: left and right arrow keys, Home and End. The address of the page records
the scenario and the step (for example `index.html#06-chain-to-tree/9`), so a step can be linked.

## The scenarios

| Scenario | What it shows |
|----------|---------------|
| A default table fills up | Nine puts into a default map; keys that share a slot form a chain; a lookup that walks a chain, a lookup that finds an empty slot, an iteration. |
| The twelfth put resizes the table | Twelve puts; the one that reaches the threshold doubles the table inside the put and regroups every chain; the iteration order that results. |
| A chain becomes a tree bin and back | Nine colliding keys; the ninth turns the chain into a tree bin; an insert into the tree, a lookup that walks the tree, removals until the bin is a chain again. |
| A long chain in a small table grows it instead | A lookup in a map with no table; nine keys in slot 0 of a 16-slot table; the ninth makes the chain too long for a tree, and a table shorter than 64 slots grows instead, three doublings inside the one put, to 128 slots. |
| A resize splits a tree bin | A tree bin of ten in slot 0 of a 64-slot table; when the count reaches the threshold the table doubles and the tree is split by one hash bit: nine keys stay and are built into a tree again, one moves and becomes a chain; a lookup in the rebuilt tree. |
| Inserts and removals churn a tree bin | Twelve colliding keys; removals from the middle, the root and the head of the list rebalance the tree; lookups, a put again, and removals until the shape of the tree, not the count of its keys, turns the bin back into a chain. |
| A split leaves two chains | Ten colliding keys put in a shuffled order, six that stay low and four that go high; when the table doubles the tree bin is split into six and four nodes, and a half of six or fewer nodes becomes a chain. |
| Below 64 slots a long chain grows the table | A map built for 12 mappings has 32 slots; nine keys in slot 0 make the chain too long, and a table shorter than 64 slots grows, to 256 slots inside the one put, instead of making a tree bin. |

Each scenario ends with a full iteration, whose badges number the nodes in the order the real iterator returned them. On
a lookup the badges number the nodes the lookup visits, in order.

## Typing your own keys

Under "Try it" type a key (a whole number from -2147483648 to 2147483647) and press Put, Remove or Get, or press
Iterate. The page performs the operation on a map it simulates, draws the result with the same code as a recorded
scenario, and shows it as the last option of the scenario list, "Your map"; the step controls, the slider and the
keyboard then step through what you did. Enter in the key field puts. "New map" starts again, built for the number of
mappings in its field (a request of 32 gives a table of 64 slots, as in the recorded scenarios) or, when the field is
empty, as a default map. A map built for more than 100 mappings is refused so that its table can be drawn. The value
of a key is `"v"` and the key, and a live map keeps at most 200 steps; after that the buttons are disabled until you
press New map. The address of the page is not written for a live map, since there is nothing to link to.

**The simulation is a port, and its only proof is a replay.** `table.js` is a JavaScript port of the single-threaded
rules of the bins of `j4work-collections`: the spread hash, the capacity rounding, lazy allocation, put and remove in chains
and tree bins, the red-black insertion and deletion, the split of a chain and of a tree bin on a resize, the presize
that a long chain in a short table asks for, and the order of an iteration. Locks, retries after a lost
compare-and-set, forwarding and reservation nodes and counter cells exist only under contention and are left out. The
port is checked by `test/table.test.js`, which feeds the operations of every recorded trace to a new simulated map and
demands that every step it produces equals the recorded one: the state including red and black nodes, the hashes, the
order of each chain, the shape of each tree, the slots touched, whether the table grew, the path of a lookup and the
result. The check covers what the recorded traces exercise; a sequence that only typing produces is not covered by it.

To link a typed sequence, put it in the address: `index.html?live=new:32,put:0,put:128,get:128,remove:0,iterate`
performs those steps on load (`new:N` starts a map built for N mappings; the others take a key where shown).

## Where the traces come from

`traces.js` and `legend.js` are generated by the manual generator, which is not part of this repository, and never
edited by hand. The traces come from its recorder: it drives a real map, and after every operation reads its table with
the reader of the state figures. Two facts are derived rather than read: which slots changed (a comparison of the state
before and after) and the path of a lookup (a walk over the state, which a test compares with the real `get`). The files
are `.js` and not `.json` so that the page works when opened from the file system, where a script may not fetch its
neighbour.

A test regenerates both files and fails when a committed file differs by one byte, and when the directory holds
anything but the generated files and the hand-written ones (`index.html`, `player.js`, `table.js`, `player.css`, this
page, `test/player.test.js` and `test/table.test.js`).

## What it cannot do

- It shows one thread. A resize in progress, a reservation node and counter cells exist only under contention and are
  drawn in the chapters as protocol figures.
- A lookup in a tree bin is drawn as the walk from the root by hash. Two keys with the same spread hash would need the
  tie-breaking of the real code; the recorder refuses such a scenario instead of guessing, and the simulated map treats
  two distinct integers with the same spread hash by their numeric order, which is what the real code does for them.
- The simulation covers `Integer` keys only: a key of another class would need its `compareTo` or the tie-break by
  class name and identity.
- A typed map is only as faithful as the port, and the port is only proved on the sequences of the recorded traces.

## Checking the page

`bin/check-interactive.sh` runs the tests of the page and of the simulated map with `node --test` (node 20 or newer, no
packages). It is not part
of `./mvnw verify`, which stays Java-only. See [gates](../../contributing/gates.md) for what it proves and cannot prove.
