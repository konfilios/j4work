# The j4work-collections manual

Up: [documentation](../README.md).

This is the reference manual of `ObjectObjectConcurrentHashMap` and `ObjectConcurrentHashSet` as they are built in
`j4work-collections`, for a competent Java developer who has never read the source of the JDK's
`ConcurrentHashMap`. It is organised by anatomy, not by task: one chapter per part of the structure, each saying what
the part is, which fields it has, which invariants hold and which code upholds them. The pages around it say why the
code looks the way it does ([design](../design/mission-and-principles.md), [rules](../contributing/readability-rules.md));
this manual says what it is.

## How to read it

Read the legend first: [00 legend](00-legend.md) defines the colour, shape and line style that every figure uses for
every kind of node and marker. After that the chapters can be read in any order, but each one assumes the ones before
it. Every chapter has the same shape: what the part is, a field table, numbered invariants, the figures, how the part
changes over time, what this means for the code, and a "Check yourself" list of questions that the chapter alone must
answer. A reader who is about to read the source finds the order in which to open the classes on
[reading the code](reading-the-code.md). Eight scenarios can also be stepped through in the
[interactive player](interactive/README.md), where you can type your own keys too: a table filling, a resize, a chain
becoming a tree bin and back, small tables growing instead of treeifying, tree bins split by a resize, a tree bin
churned by inserts and removals, a split that leaves two chains, and a presized table whose long chain grows it.

## Chapters

| Page | What it explains |
|------|------------------|
| [00 legend](00-legend.md) | the colour, shape and line style of every kind of node and marker in the figures |
| [01 table and bins](01-table-and-bins.md) | the array of buckets, and the four shapes of what hangs from a slot |
| [02 node family](02-node-family.md) | the node classes: elements and control nodes, plain and tree nodes |
| [03 counter cells](03-counter-cells.md) | the striped counter: a base count and padded counter cells |
| [04 size control](04-size-control.md) | `sizeControl`, the one field that holds capacity, threshold and resize state in turn |
| [05 lazy allocation and resize](05-lazy-allocation-and-resize.md) | allocating the table lazily and resizing it, with the forwarding protocol |
| [06 treeify and untreeify](06-treeify-and-untreeify.md) | how a chain becomes a tree bin and back |
| [07 get](07-get.md) | the lookup, which takes no lock |
| [08 put](08-put.md) | the insertion, by lock or compare-and-set |
| [09 compute and reservation](09-compute-and-reservation.md) | compute and the reservation node |
| [10 remove and clear](10-remove-and-clear.md) | removing and clearing |
| [11 traverser and weak consistency](11-traverser-and-weak-consistency.md) | the traverser and weak consistency |
| [12 views and spliterators](12-views-and-spliterators.md) | the views and spliterators |
| [13 bulk operations](13-bulk-operations.md) | `forEach`, `search` and `reduce` over every mapping, possibly on several threads |
| [14 counting](14-counting.md) | how an insertion or a removal updates the count, and `size()` |
| [15 memory model](15-memory-model.md) | every volatile, acquire and release point and its happens-before edges |
| [16 trade-offs](16-trade-offs.md) | what each class costs and buys on seven axes |
| [18 tuning](18-tuning.md) | what a user can change, what each change does, and what the code fixes |
| [19 primitive maps and sets](19-primitive-maps-and-sets.md) | the primitive maps and sets |
| [Reading the code](reading-the-code.md) | the order in which to open the classes of the hash map, with the chapter that goes with each step |
| [The interactive player](interactive/README.md) | eight recorded scenarios stepped through one operation at a time, and a map that simulates the keys you type |

## Three kinds of figure

| Kind | How it is made | Why it cannot be wrong |
|------|----------------|------------------------|
| State figure (a table with its chains and tree bins, a byte layout of a node class, the values of a field over time) | Generated as SVG text from the real classes by the manual generator, which is not part of this repository, and committed under `figures/`. | A test regenerates every figure and every page and fails when a committed file differs by one byte. |
| Protocol figure (a decision, a phase sequence, a class hierarchy) | Written by hand as a source file `diagrams/<name>.mmd` in a Mermaid subset (`classDiagram`, `flowchart` or `stateDiagram-v2`), drawn as SVG by the manual generator in the legend's colours, and embedded with `{{diagram <name>}}`. | It cannot be generated from a state, because a protocol is a rule and not a state. The SVG is regenerated and compared byte for byte like every other figure, and no page holds an inline Mermaid block, which a renderer would paint in the colours of its own theme. |
| Interactive trace (a real map stepped through one operation at a time, in a page that needs no build) | The trace recorder of the manual generator records real maps step by step into `interactive/traces.js`; the page `interactive/index.html` draws them, and also simulates the keys a reader types with a port of the bin rules that is checked by replaying every recorded trace. | Every state is read from the real object by the same reader as the state figures, and the file is regenerated and compared byte for byte. |

Numbers in the prose (constants, instance sizes, offsets) are filled in from the code by the same generator, so a
number in a chapter is the number the code has.

## What the generator cannot draw

The generator builds each map on one thread, so that the state is reproducible to the byte. Some state cannot be built
that way: counter cells exist only under contention, and a resize in progress (forwarding nodes in the table, a
`nextTable`, claimed strides) exists only while several threads are inside it. These are shown as protocol figures
(diagram sources), together with a generated byte layout of the `CounterCell` class where that helps. Each chapter that depends
on such a state says so.
