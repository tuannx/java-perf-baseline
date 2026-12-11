package dev.tonynguyen.perf;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

/**
 * Hot spot: shared counters under contention.
 * The classic lock/CAS bottleneck in metrics, rate limiters and sequence generators.
 */
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
@Threads(8)
public class CounterContentionBenchmark {

    @Param({"atomic", "adder", "synchronized"})
    public String kind;

    private final AtomicLong atomic = new AtomicLong();
    private final LongAdder adder = new LongAdder();
    private long plain;
    private final Object lock = new Object();

    @Benchmark
    public void increment(Blackhole bh) {
        switch (kind) {
            case "atomic" -> bh.consume(atomic.incrementAndGet());
            case "adder" -> adder.increment();
            case "synchronized" -> {
                synchronized (lock) {
                    bh.consume(++plain);
                }
            }
            default -> throw new IllegalStateException(kind);
        }
    }
}
