# Maps: time scorecard

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-07, run `time-d782ffaf3952`, read with the space run
`space-4b82e8f1ee48`.

Up: [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-d782ffaf3952.json](../../../../../data/scorecard/time-d782ffaf3952.json).

The time of the map structures in the time row set, one page per question and key kind. Maps and sets are never compared
on one page or one chart.

The pages of each shape, by the kind of the keys and the kind of the values:

| keys | object values | int values | long values | double values |
|---|---|---|---|---|
| object keys | [lookups](lookup-object-keys.md), [updates](update-object-keys.md), [structure](structure-object-keys.md), [threads](threads-object-keys.md), [tail](tail-object-keys.md), [radar](radar-object-keys.md) | - | - | - |
| int keys | [lookups](lookup-int-keys.md), [updates](update-int-keys.md), [structure](structure-int-keys.md), [threads](threads-int-keys.md), [tail](tail-int-keys.md), [radar](radar-int-keys.md) | [lookups](lookup-int-keys-int-values.md), [updates](update-int-keys-int-values.md), [structure](structure-int-keys-int-values.md), [threads](threads-int-keys-int-values.md), [tail](tail-int-keys-int-values.md), [radar](radar-int-keys-int-values.md) | [lookups](lookup-int-keys-long-values.md), [updates](update-int-keys-long-values.md), [structure](structure-int-keys-long-values.md), [threads](threads-int-keys-long-values.md), [tail](tail-int-keys-long-values.md), [radar](radar-int-keys-long-values.md) | [lookups](lookup-int-keys-double-values.md), [updates](update-int-keys-double-values.md), [structure](structure-int-keys-double-values.md), [threads](threads-int-keys-double-values.md), [tail](tail-int-keys-double-values.md), [radar](radar-int-keys-double-values.md) |
| long keys | [lookups](lookup-long-keys.md), [updates](update-long-keys.md), [structure](structure-long-keys.md), [threads](threads-long-keys.md), [tail](tail-long-keys.md), [radar](radar-long-keys.md) | [lookups](lookup-long-keys-int-values.md), [updates](update-long-keys-int-values.md), [structure](structure-long-keys-int-values.md), [threads](threads-long-keys-int-values.md), [tail](tail-long-keys-int-values.md), [radar](radar-long-keys-int-values.md) | [lookups](lookup-long-keys-long-values.md), [updates](update-long-keys-long-values.md), [structure](structure-long-keys-long-values.md), [threads](threads-long-keys-long-values.md), [tail](tail-long-keys-long-values.md), [radar](radar-long-keys-long-values.md) | [lookups](lookup-long-keys-double-values.md), [updates](update-long-keys-double-values.md), [structure](structure-long-keys-double-values.md), [threads](threads-long-keys-double-values.md), [tail](tail-long-keys-double-values.md), [radar](radar-long-keys-double-values.md) |

- [Lookups, object keys](lookup-object-keys.md)
- [Updates, object keys](update-object-keys.md)
- [Size, emptiness and iteration, object keys](structure-object-keys.md)
- [Scaling from one to four threads, object keys](threads-object-keys.md)
- [Tail latency, object keys](tail-object-keys.md)
- [Radar charts, object keys](radar-object-keys.md)
- [Lookups, int keys](lookup-int-keys.md)
- [Updates, int keys](update-int-keys.md)
- [Size, emptiness and iteration, int keys](structure-int-keys.md)
- [Scaling from one to four threads, int keys](threads-int-keys.md)
- [Tail latency, int keys](tail-int-keys.md)
- [Radar charts, int keys](radar-int-keys.md)
- [Lookups, int keys, int values](lookup-int-keys-int-values.md)
- [Updates, int keys, int values](update-int-keys-int-values.md)
- [Size, emptiness and iteration, int keys, int values](structure-int-keys-int-values.md)
- [Scaling from one to four threads, int keys, int values](threads-int-keys-int-values.md)
- [Tail latency, int keys, int values](tail-int-keys-int-values.md)
- [Radar charts, int keys, int values](radar-int-keys-int-values.md)
- [Lookups, int keys, long values](lookup-int-keys-long-values.md)
- [Updates, int keys, long values](update-int-keys-long-values.md)
- [Size, emptiness and iteration, int keys, long values](structure-int-keys-long-values.md)
- [Scaling from one to four threads, int keys, long values](threads-int-keys-long-values.md)
- [Tail latency, int keys, long values](tail-int-keys-long-values.md)
- [Radar charts, int keys, long values](radar-int-keys-long-values.md)
- [Lookups, int keys, double values](lookup-int-keys-double-values.md)
- [Updates, int keys, double values](update-int-keys-double-values.md)
- [Size, emptiness and iteration, int keys, double values](structure-int-keys-double-values.md)
- [Scaling from one to four threads, int keys, double values](threads-int-keys-double-values.md)
- [Tail latency, int keys, double values](tail-int-keys-double-values.md)
- [Radar charts, int keys, double values](radar-int-keys-double-values.md)
- [Lookups, long keys](lookup-long-keys.md)
- [Updates, long keys](update-long-keys.md)
- [Size, emptiness and iteration, long keys](structure-long-keys.md)
- [Scaling from one to four threads, long keys](threads-long-keys.md)
- [Tail latency, long keys](tail-long-keys.md)
- [Radar charts, long keys](radar-long-keys.md)
- [Lookups, long keys, int values](lookup-long-keys-int-values.md)
- [Updates, long keys, int values](update-long-keys-int-values.md)
- [Size, emptiness and iteration, long keys, int values](structure-long-keys-int-values.md)
- [Scaling from one to four threads, long keys, int values](threads-long-keys-int-values.md)
- [Tail latency, long keys, int values](tail-long-keys-int-values.md)
- [Radar charts, long keys, int values](radar-long-keys-int-values.md)
- [Lookups, long keys, long values](lookup-long-keys-long-values.md)
- [Updates, long keys, long values](update-long-keys-long-values.md)
- [Size, emptiness and iteration, long keys, long values](structure-long-keys-long-values.md)
- [Scaling from one to four threads, long keys, long values](threads-long-keys-long-values.md)
- [Tail latency, long keys, long values](tail-long-keys-long-values.md)
- [Radar charts, long keys, long values](radar-long-keys-long-values.md)
- [Lookups, long keys, double values](lookup-long-keys-double-values.md)
- [Updates, long keys, double values](update-long-keys-double-values.md)
- [Size, emptiness and iteration, long keys, double values](structure-long-keys-double-values.md)
- [Scaling from one to four threads, long keys, double values](threads-long-keys-double-values.md)
- [Tail latency, long keys, double values](tail-long-keys-double-values.md)
- [Radar charts, long keys, double values](radar-long-keys-double-values.md)
