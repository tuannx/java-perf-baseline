# java-perf-baseline

JMH micro-benchmarks for the multi-threading hot spots that show up in
high-throughput Java backends, with **automatic CI benchmarking**: every push
to `main` runs the suite on GitHub Actions and publishes the score table in
the job summary (raw JSON kept as a build artifact).

## Hot spots covered

| Benchmark | Question it answers |
|---|---|
| `CounterContentionBenchmark` | Shared counter under 8 threads: `AtomicLong` vs `LongAdder` vs `synchronized` |
| `MapContentionBenchmark` | Shared cache (90% reads / 10% writes): `ConcurrentHashMap` vs `synchronizedMap` |
| `QueueThroughputBenchmark` | Producer-consumer handoff, 4+4 threads: `ArrayBlockingQueue` vs `LinkedBlockingQueue` |
| `ParallelProcessingBenchmark` | CPU batch transform over 1M elements: sequential stream vs `parallelStream` |

## Run locally

```bash
mvn package -DskipTests
java -jar target/benchmarks.jar            # full run
java -jar target/benchmarks.jar -f 1 -wi 3 -w 1s -i 3 -r 1s   # CI profile
```

## Reading the numbers

Scores are throughput (ops/ms, higher is better) measured on the CI runner —
treat them as a *baseline for relative comparison* between the variants in
each benchmark, not as absolute hardware numbers. The patterns mirror
production shapes: contended counters (metrics, sequences), shared caches,
bounded-queue listener pipelines, and CPU batch work.
