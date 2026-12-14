package dev.tonynguyen.perf;

import org.openjdk.jmh.annotations.*;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

/**
 * Hot spot: CPU-bound batch transform — when does parallelStream actually pay
 * versus a plain sequential loop (fork/join overhead vs core scaling)?
 */
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@State(Scope.Benchmark)
public class ParallelProcessingBenchmark {

    @Param({"loop", "sequential", "parallel"})
    public String kind;

    @Param({"1000", "1000000"})
    public int size;

    private double[] data;

    @Setup(Level.Trial)
    public void setup() {
        data = new double[size];
        Arrays.setAll(data, i -> i * 0.5 + 1);
    }

    @Benchmark
    public double transform() {
        return switch (kind) {
            case "loop" -> {
                double sum = 0.0;
                for (double x : data) {
                    sum += Math.sqrt(x) * Math.sin(x);
                }
                yield sum;
            }
            case "sequential" -> Arrays.stream(data).map(x -> Math.sqrt(x) * Math.sin(x)).sum();
            case "parallel" -> Arrays.stream(data).parallel().map(x -> Math.sqrt(x) * Math.sin(x)).sum();
            default -> throw new IllegalStateException(kind);
        };
    }
}
