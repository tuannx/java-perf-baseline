package dev.tonynguyen.perf;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Hot spot: producer-consumer handoff through a bounded queue
 * (the SQS/listener pattern, in-process): queue choice decides backpressure behaviour.
 */
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
public class QueueThroughputBenchmark {

    private static final int CAPACITY = 1024;

    @State(Scope.Group)
    public static class Handoff {
        public BlockingQueue<Integer> abq;
        public BlockingQueue<Integer> lbq;

        @Setup(Level.Trial)
        public void setup() {
            abq = new ArrayBlockingQueue<>(CAPACITY);
            lbq = new LinkedBlockingQueue<>(CAPACITY);
        }

        @Setup(Level.Iteration)
        public void resetQueues() {
            abq.clear();
            lbq.clear();
        }
    }

    @Benchmark
    @Group("arrayBlocking")
    @GroupThreads(4)
    public void abqProduce(Handoff h) throws InterruptedException {
        h.abq.put(1);
    }

    @Benchmark
    @Group("arrayBlocking")
    @GroupThreads(4)
    public void abqConsume(Handoff h, Blackhole bh) throws InterruptedException {
        bh.consume(h.abq.take());
    }

    @Benchmark
    @Group("linkedBlocking")
    @GroupThreads(4)
    public void lbqProduce(Handoff h) throws InterruptedException {
        h.lbq.put(1);
    }

    @Benchmark
    @Group("linkedBlocking")
    @GroupThreads(4)
    public void lbqConsume(Handoff h, Blackhole bh) throws InterruptedException {
        bh.consume(h.lbq.take());
    }
}
