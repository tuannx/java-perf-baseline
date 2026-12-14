package dev.tonynguyen.perf;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class BenchmarksSanityTest {

    @Test
    void parallelProcessingVariantsAgreeOnResult() {
        double loop = runTransform("loop", 1000);
        double seq = runTransform("sequential", 1000);
        double par = runTransform("parallel", 1000);
        assertEquals(loop, seq, 1e-6);
        assertEquals(loop, par, 1e-6);
    }

    @Test
    void mapContentionVariantsReturnValue() {
        for (String kind : new String[]{"concurrentHashMap", "synchronizedMap"}) {
            MapContentionBenchmark bench = new MapContentionBenchmark();
            bench.kind = kind;
            bench.setup();
            assertNotNull(bench.mixedAccess());
        }
    }

    @Test
    void queueThroughputResetClearsLeftoverItems() throws Exception {
        QueueThroughputBenchmark.Handoff h = new QueueThroughputBenchmark.Handoff();
        h.setup();
        h.abq.put(1);
        h.lbq.put(1);
        h.resetQueues();
        assertEquals(0, h.abq.size());
        assertEquals(0, h.lbq.size());
    }

    private static double runTransform(String kind, int size) {
        ParallelProcessingBenchmark bench = new ParallelProcessingBenchmark();
        bench.kind = kind;
        bench.size = size;
        bench.setup();
        return bench.transform();
    }
}
