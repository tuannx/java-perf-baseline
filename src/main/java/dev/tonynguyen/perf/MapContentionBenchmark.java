package dev.tonynguyen.perf;

import org.openjdk.jmh.annotations.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/**
 * Hot spot: shared in-memory maps/caches under mixed read-write load.
 * ConcurrentHashMap striping vs a single global lock.
 */
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
@Threads(8)
public class MapContentionBenchmark {

    @Param({"concurrentHashMap", "synchronizedMap"})
    public String kind;

    private Map<Integer, Integer> map;
    private static final int KEY_SPACE = 10_000;

    @Setup(Level.Trial)
    public void setup() {
        Map<Integer, Integer> base = new HashMap<>();
        for (int i = 0; i < KEY_SPACE; i++) {
            base.put(i, i);
        }
        map = switch (kind) {
            case "concurrentHashMap" -> new ConcurrentHashMap<>(base);
            case "synchronizedMap" -> Collections.synchronizedMap(new HashMap<>(base));
            default -> throw new IllegalStateException(kind);
        };
    }

    /** 90% reads / 10% writes, the usual cache shape. */
    @Benchmark
    public Integer mixedAccess() {
        int key = ThreadLocalRandom.current().nextInt(KEY_SPACE);
        if (ThreadLocalRandom.current().nextInt(10) == 0) {
            return map.put(key, key + 1);
        }
        return map.get(key);
    }
}
