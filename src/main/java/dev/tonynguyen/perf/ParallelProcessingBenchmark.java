package dev.tonynguyen.perf;

import org.openjdk.jmh.annotations.*;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

/**
 * Hot spot: CPU-bound batch transform — when does parallelStream actually pay
 * versus a plain sequential loop (fork/join overhead vs core scaling)?
 */
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
public class ParallelProcessingBenchmark {

    @Param({"sequential", "parallel"})
    public String kind;

    private double[] data;

    @Setup(Level.Trial)
    public void setup() {
        data = new double[1_000_000];
        Arrays.setAll(data, i -> i * 0.5 + 1);
    }

    @Benchmark
    public double transform() {
        return switch (kind) {
            case "sequential" -> Arrays.stream(data).map(x -> Math.sqrt(x) * Math.sin(x)).sum();
            case "parallel" -> Arrays.stream(data).parallel().map(x -> Math.sqrt(x) * Math.sin(x)).sum();
            default -> throw new IllegalStateException(kind);
        };
    }
}
