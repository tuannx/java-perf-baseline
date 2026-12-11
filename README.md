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

## Latest CI results

GitHub Actions run [48851029461](https://github.com/tuannx/java-perf-baseline/actions/runs/48851029461), 2026-12-11 (CI profile: 1 fork, 3×1s warmup, 3×1s measurement; runner CPU is shared, so ratios between variants are the stable signal):

| Benchmark | Variant | Score |
|---|---|---:|
| Counter, 8 threads | LongAdder | 365,735 ops/ms |
| Counter, 8 threads | AtomicLong | 43,008 ops/ms |
| Counter, 8 threads | synchronized | 6,536 ops/ms |
| Map 90/10, 8 threads | ConcurrentHashMap | 82,381 ops/ms |
| Map 90/10, 8 threads | synchronizedMap | 10,831 ops/ms |
| Queue handoff, 4+4 threads | ArrayBlockingQueue | 21,618 ops/ms |
| Queue handoff, 4+4 threads | LinkedBlockingQueue | 16,539 ops/ms |
| Batch transform, 1M elements | parallelStream | 110.0 ops/s |
| Batch transform, 1M elements | sequential | 50.8 ops/s |

Headline ratios from that run: **LongAdder ≈ 8.5× AtomicLong** (≈56× a synchronized counter), **ConcurrentHashMap ≈ 7.6× synchronizedMap**, **parallelStream ≈ 2.2× sequential**.
