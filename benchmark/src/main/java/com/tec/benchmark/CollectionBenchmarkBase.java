package com.tec.benchmark;

import org.openjdk.jmh.annotations.*;

import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * Base class for collection benchmarks providing common setup and utilities.
 */
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 30, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 10, time = 60, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@State(Scope.Thread)
public abstract class CollectionBenchmarkBase {
    
    protected static final int[] COLLECTION_SIZES = {100, 1000, 10000, 100000, 1000000};
    protected static final int SMALL_SIZE = 100;
    protected static final int MEDIUM_SIZE = 10000;
    protected static final int LARGE_SIZE = 1000000;
    
    protected Random random;
    
    @Setup(Level.Trial)
    public void setupTrial() {
        random = new Random(42); // Fixed seed for reproducibility
    }
    
    @Setup(Level.Iteration)
    public void setupIteration() {
        // Reset random each iteration for consistency
        random = new Random(42);
    }
    
    /**
     * Get a list populated with the specified number of integers.
     */
    protected List<Integer> getPopulatedList(List<Integer> list, int size) {
        list.clear();
        for (int i = 0; i < size; i++) {
            list.add(i);
        }
        return list;
    }
    
    /**
     * Get a random index within the list bounds.
     */
    protected int getRandomIndex(int size) {
        return random.nextInt(size);
    }
    
    /**
     * Get a random value for insertion.
     */
    protected int getRandomValue() {
        return random.nextInt();
    }
}
