# Size classes

Up: [scorecard](README.md).

A container's cost per entry is the wrong figure for most code, because most containers are nearly empty. We therefore
report every space and time measurement per **size class**. The class names and ranges below are the framework's
definition.

## The classes

| Class | Entries | Fill level the scorecard measures | Why it is its own class |
|-------|---------|-----------------------------------|-------------------------|
| **EMPTY** | 0, never written | 0 | The fixed cost of the container object. Lazy allocation decides everything here. |
| **ONE** | 1 | 1 | The "single value" case. A table sized for sixteen entries holding one is pure waste. |
| **TINY** | 2 to 4 | 4 | Fits one cache line of references; scanning beats hashing. |
| **SMALL** | 5 to 16 | 16 | Still cheaper to scan than to hash and chain for many key types; the "fewer than twenty" band. |
| **MEDIUM** | 17 to 256 | 256 | Hashing wins; table waste (load factor) starts to matter. |
| **LARGE** | 257 to 65,536 | 65,536 | Cache behaviour and resize cost dominate. |
| **HUGE** | more than 65,536 | 1,048,576 | TLB reach, humongous arrays, resize pauses, parallel bulk operations. |

The scorecard measures the **upper edge** of each range, because a container sized for the upper edge is the worst case
of its class. A measurement at the upper edge says nothing about the lower edge; the intercept and slope tables fill
that gap by fitting a line through every measured level.

## Cleared

What a container retains after `clear()` is not a size class: it depends on how big the container got before it was
cleared, and a fixed number of insertions says nothing about either a small or a large container. The scorecard
therefore measures it from three named classes, and the origin is part of the name:

| Origin | Insertions before `clear()` | What it shows |
|--------|-----------------------------|---------------|
| **cleared from MEDIUM (256)** | 256 | What a table that grew to the MEDIUM edge keeps once it is emptied. |
| **cleared from LARGE (65,536)** | 65,536 | What a table that grew to the LARGE edge keeps once it is emptied. Rows limited to fewer entries (linear-scan arrays, copy-on-write containers) have no figure. |
| **cleared from HUGE (1,048,576)** | 1,048,576 | What a table that grew to the HUGE edge keeps once it is emptied. Left out when the run skips HUGE. |

The bytes are structure bytes of the container after `clear()`, read against the EMPTY row of the same implementation:
the difference is what the table, the arrays and the nodes still hold. They never enter the intercept and slope fit,
which uses the fill levels from ONE up. The scorecard page has the section "What `clear()` leaves behind".

## The multiplication rule

Profiles with millions of containers (see [profiles](profiles.md), P1) are read as EMPTY, ONE, TINY and SMALL
**multiplied by the number of containers**. That product, not the per-entry figure, is the headline for those profiles.
One million `ONE` containers that each carry sixteen empty slots is a 64 MB table of nothing, whatever the per-entry
slope says.

## Why the HUGE class can be skipped

The HUGE class is a million entries per container and the slowest cell to produce. The generator skips it on request
(`--skip-huge`) and says so in the page it renders. All other classes are always measured.

## What this means for the code

- Any benchmark or footprint claim in a page names its size class.
- A change of boundary is a maintainers' decision; it regenerates the scorecard and is recorded in this page's status
  line.
