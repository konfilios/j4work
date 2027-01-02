# Design

Up: [documentation](../README.md).

This area holds the decisions behind the code, each with its reasons: the mission and the principles every page
follows, the verbatim reference copy and the rewrite proven against it, the shared core, the layout of the packages,
the nullness contracts, the API of the primitive collections, the sorted skip lists and the points at which a table can
be built to behave differently. It is for a reader who wants to know why the code looks the way it does, and for a
contributor who is about to change one of these decisions. How the result works is in the [manual](../how-it-works/README.md).

| Page | What it answers |
|------|-----------------|
| [Mission and principles](mission-and-principles.md) | Why the program exists and the five principles every other page follows. |
| [Reference oracle and local modifications](reference-oracle-and-local-modifications.md) | The verbatim JDK copy, the seven kinds of local modification, why losing `@Contended` cost 28 %, upstream-watch procedure. |
| [Un-nesting and the package boundary](un-nesting-and-package-boundary.md) | 52 nested types become standalone classes; the package is the encapsulation boundary. |
| [Shared core by inheritance](shared-core-by-inheritance.md) | One abstract table core, a map and a set on top; why not composition. |
| [Package layout](package-layout.md) | The six exported packages and the unexported ones, the placement rule, what a collection may rely on from the core, the two axes of the package names and the alternatives that were weighed. |
| [Nullness contracts](nullness-contracts.md) | JSpecify 1.0.1, non-null by default, NullAway at error level; where `@Nullable` appears; why a control node is not a keyed node. |
| [Primitive API design](primitive-api-design.md) | The primitive collections' API: survey of six libraries, the functional interfaces, the compute family in three tiers, the boolean and sentinel forms, the primitive sets. |
| [Variation points](variation-points.md) | The thirteen things a table can be built to do differently, which class owns each and what it trades, and how each is exposed. |
| [Eclipse Collections adapters](eclipse-collections-adapters.md) | Why the adapters are subclasses of the published bases and not wrappers, why no type of Eclipse's implementation is in a signature, the stored null, live views against copies, atomicity, the serial forms and equality. |
| [fastutil adapters](fastutil-adapters.md) | Why the adapters are subclasses of the published bases, why they implement fastutil's interfaces and not the library's own, why the module has two packages and no module descriptor, the stored null, the default return value, views and iterators, atomicity, the serial forms and equality, and the sorted sets and maps: their views, iterators and what they leave out. |
| [Jackson support](jackson-support.md) | What the Jackson 3 and Jackson 2 support covers and leaves out: why the primitive maps and sets have a module, why the object collections have none, why a duplicate key is refused by our maps and the last value wins in the adapters, why the Eclipse adapters need an artifact and the fastutil adapters do not. |
| [Primitive skip lists](primitive-skip-lists.md) | Why the sorted collections are skip lists that box nothing: the structure, the three deletion forms, what is promised to several threads and what is not, and what was left out. |
| [Shrink on clear](shrink-on-clear.md) | The clearing transfer: a policy value that returns a cleared table to its initial length; the trade against clear-and-refill; how a traversal crosses a shorter table. |
| [What the readable form costs](what-the-readable-form-costs.md) | What the generic map costs against the JDK's class in classes, methods and lines of code, where the extra methods are, what the primitive and adapter modules add, the protected surface, and what was left out. |
| [Counts of the readable form](readable-form-counts.md) | The generated table of classes, methods and code lines of every scope. |
