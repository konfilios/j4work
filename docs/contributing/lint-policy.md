# Lint policy

Up: [contributing](README.md).

`j4work-collections` compiles with the strictest settings we could turn on, and a lint is never satisfied by changing what the
code does. A check that flags behaviour the algorithm is built on is turned off for the module, in one documented place,
with a one-line reason. Nothing is suppressed at a single site, and no code is bent to appease a check.

## The strict build

- `javac -Xlint:all -Werror`, and Error Prone with its default checks as errors, on every main source of `j4work-collections`.
- Checkstyle in fail mode over the whole package tree, with an empty suppression list (see
  [readability rules](readability-rules.md)).
- `-Xlint:exports` on (an exported type may not expose an internal one).
- Vendored and generated sources (the pristine `upstream/` copy, generated TCK arms, which are checked in under
  `src/test/generated/tck` and `src/test/generated/upstream`) are excluded from Error Prone by path. That is scoping of
  vendored code, not suppression.
- A `lint-report` build profile relaxes `-Werror` so a single pass lists every finding instead of stopping at the first:
  `./mvnw -P lint-report clean compile`.
- On JDK 21 Error Prone needs the `--add-exports` and `--add-opens` flags that `.mvn/jvm.config` holds.

## The rule: a lint never changes behaviour

A rewrite that satisfies a check by changing behaviour is not acceptable, however good it is otherwise (Checkstyle
2,156 to 0, worst cyclomatic complexity 39 to 10). In one rewrite, five changes of behaviour and one extra object per
map (24 bytes) were introduced to satisfy compiler and Error Prone checks; the table lists the four changes of
behaviour that were recorded, and the object:

| Change made to satisfy a lint | Reverted to |
|-------------------------------|-------------|
| `Thread.yield()` replaced by `parkNanos(1)` in the table-initialisation spin | `Thread.yield()`, as the reference |
| `catch (Throwable)` in the resize path narrowed to `OutOfMemoryError` | `catch (Throwable)`, as the reference |
| the copy constructor's resize semantics changed | the reference's: set `sizeControl`, then `putAll` |
| identity comparison (`==`) replaced by `super.equals` / `Objects.equals` contortions | plain `==` for identity (a hash table is built on node identity; `Node.equals` is the `Map.Entry` contract, a different thing) |
| a separate counters object per map (24 bytes per map) | counter state as fields of the map, as in the JDK |

`FootprintParityTest` was added in the same round and pins the map byte for byte to the extraction at 0, 1, 4, 16 and
1,000 entries. The rule that came out of it:

When a check flags intended semantics, the underlying issue is a false positive. Disable that check for the module under
the "Lint policy" comment in the POM, with a one-line reason. Never per-site suppression, never code contortion, never
an algorithm change. Behaviour is checked against the reference oracle; the oracle wins.

## The disabled checks

Exactly these, each with the reason recorded in the POM:

| Check | Why it is off |
|-------|---------------|
| Error Prone `ThreadPriorityCheck` | table initialisation spins with `Thread.yield()` exactly as the JDK does, so the thread that won the race gets the CPU; the check dislikes any reliance on the scheduler |
| javac `this-escape` | the copy constructor calls `putAll`, as the JDK's does, and a resize started from there hands the map to the resize helper; that is the upstream design, and the classes are open to subclassing, so the constructor cannot avoid an overridable call by the class being final |
| Error Prone `JdkObsolete` | `keys()` and `elements()` return `Enumeration`s, which the public API requires, and the key and value iterators implement `Enumeration` as the JDK's do |
| Error Prone `ReferenceEquality` | a concurrent hash table is built on node and table identity: a locked bucket is valid only while its first node is the very object that was locked, and keys are tested for identity before `equals` |
| Error Prone `TypeParameterUnusedInFormals` | `MapNodes.valueOf(node)` reads the value of a node whose value type the node's static type does not carry; the one unchecked cast lives in that named method so that no call site needs a type witness or a cast |
| javac `module` (module `j4work-collections-jackson3` only) | the module is named `org.j4work.collections.jackson3` because it carries the major version of Jackson on purpose, as its artifact does, and the category reports a terminal digit in that name; the category's other findings cannot be had without this one |
| javac `module` (module `j4work-collections-eclipse-jackson3` only) | the module is named `org.j4work.collections.eclipse.jackson3` because it carries the major version of Jackson on purpose, as its artifact does, and the category reports a terminal digit in that name; the category's other findings cannot be had without this one |
| javac `module` (module `j4work-collections-jackson2` only) | the module is named `org.j4work.collections.jackson2` because it carries the major version of Jackson on purpose, as its artifact does, and the category reports a terminal digit in that name; the category's other findings cannot be had without this one |
| javac `serial` (module `j4work-collections-jackson2` only) | Jackson 2's `StdSerializer` and `StdDeserializer` implement `java.io.Serializable`; the serializers and deserializers of this module inherit it, hold state that is not serializable and are never written to an object stream by this module; the lint would ask each for a `serialVersionUID` and for transient fields, which would pretend a serial form that does not exist |
| javac `module` (module `j4work-collections-eclipse-jackson2` only) | the module is named `org.j4work.collections.eclipse.jackson2` because it carries the major version of Jackson on purpose, as its artifact does, and the category reports a terminal digit in that name; the category's other findings cannot be had without this one |
| javac `serial` (module `j4work-collections-eclipse-jackson2` only) | Jackson 2's `StdSerializer` and `StdDeserializer` implement `java.io.Serializable`; the serializers and deserializers of this module inherit it, hold state that is not serializable and are never written to an object stream by this module; the lint would ask each for a `serialVersionUID` and for transient fields, which would pretend a serial form that does not exist |

On the extracted CHM, before the rewrite, Error Prone's default checks reported: `ReferenceEquality` 71,
`MissingOverride` 19, `AssignmentExpression` 7, `UnusedVariable` 2, `PatternMatchingInstanceof` 1. The rewrite fixed all
of them except the identity one, which is policy.

Alongside the lints, Checkstyle forbids shift operators outside four named helper classes (`NodeHash`, `SizeControl`,
`CounterProbe`, `TreeBinLockState`); the exemption is part of that one rule, not a debt list.

## `@SuppressWarnings`

None, except four tolerated forms. The first is `"unchecked"` written on a local variable declaration that carries the
cast generics cannot express (such as `(K) node.key` from `Object`-typed fields), with a one-line reason; the declared
type of that local may carry type-use annotations. The second is `"unchecked"` on a method that overrides an interface
method with a generic varargs parameter, whose declaration javac cannot accept without it; it is written exactly as
`@SuppressWarnings("unchecked") // Generic varargs of an interface method`, and a test of the module that has one
checks, for each such line, that the method is a varargs method that overrides an interface method. The third is
`"unchecked"` on a public method that is neither static nor final, takes a generic varargs parameter and overrides no
interface method, where `@SafeVarargs` cannot remove the warning because it requires a static or final method and a
final method would close it to overriding; it is written exactly as
`@SuppressWarnings("unchecked") // Generic varargs of a method open to overriding`, and a test of the module that has
one checks, for each such line, that the method has the properties listed. (A static method takes `@SafeVarargs`
instead.) The fourth is for a container that keeps a null of the caller's own type variable behind a marker object:
the one method of the marker's class that turns a stored form back into the value carries
`@SuppressWarnings("NullAway") // A stored null is returned as the caller's V`, because the nullness checker cannot
know that null comes back only when the caller's type argument admitted one. A module that has it holds the line to
exactly that one method by a test. A Checkstyle regexp rejects any other `@SuppressWarnings`.

## What this means for the code

- If a lint objects to something the oracle also does, the answer is a POM line with a reason, never a rewrite.
- If a lint objects to something the oracle does not do, fix the code.
- Adding a disabled check is a design change: update this table in the same commit.
