# 00 Legend

Up: [How it works](README.md). Next: [01 Table and bins](01-table-and-bins.md).

Every figure of this manual draws the same things the same way: one colour, one outline and one line style for each kind
of node, each kind of field and each kind of pointer. This page lists them all. It is generated from the one definition
in code that the figures themselves use, so the swatches below cannot differ from the drawings, and a colour, outline or
label changed in the code changes this page and every figure in the same commit.

## How to read a figure

Colour never carries meaning alone. Every kind also has its own outline (rectangle, ellipse, hexagon, diamond, tag), so
a figure still reads in grey scale. Where a figure shows a table, the slots are in a column on the left, a chain runs to
the right of its slot, and an arrow always points from the holder of a reference to the object it refers to. Where a
figure shows bytes, the left edge is the start of the object, one drawn unit is a fixed number of bytes within a figure,
and the number under a run of bytes is its offset.

## Shapes and colours

![The vocabulary has 20 shapes and 3 kinds of arrow. Shapes: table slot (rectangle, fill #e5e7eb); empty slot (rectangle, fill #ffffff); list bin node (rectangle, fill #bfdbfe); tree node (ellipse, fill #fca5a5); tree node (red) (ellipse, fill #dc2626); tree node (black) (ellipse, fill #374151); tree-bin head (hexagon, fill #5eead4); forwarding node (tag (a pentagon pointing right), fill #fcd34d); reservation node (diamond, fill #c4b5fd); locked bin (rectangle, fill #fdba74); object header (rectangle, fill #cbd5e1); final field (rectangle, fill #bef264); plain field (rectangle, fill #f5f5f4); volatile field (rectangle, fill #f0abfc); explicit padding (rectangle, fill #a7f3d0); free tail bytes (rectangle, fill #fef9c3); hole (rectangle, fill #fb7185); step (rectangle, fill #ffffff); decision (diamond, fill #ffffff); start or end (circle, fill #334155). Arrows: next link (solid line, colour #111827); tree link (solid line, colour #6b7280); release/acquire edge (dashed line, colour #0369a1).](figures/legend.svg)

| Entry | Diagram class | Outline | Fill | Stroke | Line | Meaning |
|-------|---------------|---------|------|--------|------|---------|
| table slot | `table_slot` | rectangle | `#e5e7eb` | `#374151` | solid, 1 wide | One element of the bucket array, with its index. It holds the first node of its bucket, or nothing. |
| empty slot | `empty_slot` | rectangle | `#ffffff` | `#9ca3af` | dashed (6 4), 1 wide | A slot that holds nothing: no key has hashed to it. |
| list bin node | `list_node` | rectangle | `#bfdbfe` | `#1d4ed8` | solid, 1 wide | An element node in a plain chain, linked to the next one through its next field. |
| tree node | `tree_node` | ellipse | `#fca5a5` | `#991b1b` | solid, 1 wide | An element node of a tree bucket, either colour; the class-level colour of the tree node family. |
| tree node (red) | `tree_node_red` | ellipse | `#dc2626` | `#7f1d1d` | solid, 1 wide | A tree node whose red flag is set. |
| tree node (black) | `tree_node_black` | ellipse | `#374151` | `#111827` | solid, 1 wide | A tree node whose red flag is clear. |
| tree-bin head | `tree_bin_head` | hexagon | `#5eead4` | `#0f766e` | solid, 1 wide | The control node that stands in a slot whose bucket became a red-black tree. It holds no key. |
| forwarding node | `forwarding_node` | tag (a pentagon pointing right) | `#fcd34d` | `#b45309` | solid, 1 wide | The control node a resize leaves in a slot of the old table once that bucket has moved. |
| reservation node | `reservation_node` | diamond | `#c4b5fd` | `#5b21b6` | solid, 1 wide | The placeholder a compute puts in an empty slot while it runs the caller's function. |
| locked bin | `locked_bin` | rectangle | `#fdba74` | `#c2410c` | solid, 3 wide | A bucket whose first node is locked by a writer. |
| object header | `object_header` | rectangle | `#cbd5e1` | `#475569` | solid, 1 wide | The bytes the virtual machine keeps in front of the fields of every object. |
| final field | `final_field` | rectangle | `#bef264` | `#4d7c0f` | solid, 1 wide | A field that is written once, in the constructor. |
| plain field | `plain_field` | rectangle | `#f5f5f4` | `#78716c` | solid, 1 wide | A field that is neither final nor volatile; its readers rely on a lock or on a happens-before edge. |
| volatile field | `volatile_field` | rectangle | `#f0abfc` | `#a21caf` | solid, 1 wide | A volatile field: every read sees the latest write. |
| explicit padding | `padding_field` | rectangle | `#a7f3d0` | `#047857` | solid, 1 wide | Fields that are never used, there to keep a hot field away from its neighbours. |
| free tail bytes | `free_tail` | rectangle | `#fef9c3` | `#a16207` | dashed (2 3), 1 wide | Padding after the last field, up to the 8-byte alignment of the object. |
| hole | `hole` | rectangle | `#fb7185` | `#be123c` | dashed (2 3), 1 wide | Unused bytes between two fields. |
| step | `step` | rectangle | `#ffffff` | `#334155` | solid, 1 wide | A box of a protocol diagram: a step of a flowchart, a class of a class diagram or a state of a state diagram. |
| decision | `decision` | diamond | `#ffffff` | `#334155` | solid, 1 wide | A question of a flowchart; the edges that leave it are labelled with the answers. |
| start or end | `start_end` | circle | `#334155` | `#334155` | solid, 1 wide | The start or the end of a state diagram. |

## Arrows

| Entry | Colour | Line | Meaning |
|-------|--------|------|---------|
| next link | `#111827` | solid, 2 wide | The pointer from a node to the next node of its chain. |
| tree link | `#6b7280` | solid, 1 wide | The pointer from a tree node to its left or right child. |
| release/acquire edge | `#0369a1` | dashed (6 4), 2 wide | A write with release semantics and the read with acquire semantics that observes it. |

A node drawn without an outgoing arrow has a `next` that is null. A slot drawn dashed holds nothing.

## Reading the byte layouts

A layout figure shows each class twice, once under the layout of the running JDK 21 (a 12-byte object header, 4-byte
references) and once under simulated compact object headers (an 8-byte header, 4-byte references). Both are computed by
the JOL layouter with fixed parameters, not read from the machine that draws them. Fields are shown in the order the
virtual machine places them, which is not the order they are declared in. The two numbers a reader most often wants are
the size of the object (written at the end of the strip) and the free tail: the bytes between the last field and the end
of the object, which a field of that size or less could use without making the object larger.

## Protocol diagrams

A diagram that shows a rule rather than a state (a decision, a phase sequence, a class hierarchy) is written as a source
file under `diagrams/`, in a small subset of the Mermaid syntax: flowcharts, class diagrams and state diagrams. The
manual generator, which is not part of this repository, lays it out and draws it as an SVG figure, so that it looks the
same in every renderer and in every colour theme of an editor; a page embeds it with a `diagram` placeholder, and the
description in words is generated from the source. The colours come only from this legend: a source gives a node the
colours of an entry with `class name,name diagram_class`, using the name of the entry in the "Diagram class" column of
the table above, and a `classDef` line is refused. A node with no class is a plain box, a question or a start or end,
whichever its syntax says.

## What this means for the code

- A new kind of node or marker is added to `VocabularyKind` first. A test then insists that every node class of
  `j4work-collections` has an entry and that no two entries share a colour.
- A figure never chooses a colour. It asks the vocabulary, so changing one entry here recolours every figure.
- This page and the figures are regenerated by the manual generator, which is not part of this repository; a test fails
  when the committed copy differs from the regeneration by one byte.

Up: [How it works](README.md). Next: [01 Table and bins](01-table-and-bins.md).
