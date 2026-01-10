package com.tec.benchmark;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Benchmark for ArrayList operations.
 */
@State(Scope.Benchmark)
public class ArrayListBenchmark extends CollectionBenchmarkBase {
    
    private List<Integer> smallList;
    private List<Integer> mediumList;
    private List<Integer> largeList;
    
    @Setup(Level.Trial)
    @Override
    public void setupTrial() {
        super.setupTrial();
        smallList = new ArrayList<>();
        mediumList = new ArrayList<>();
        largeList = new ArrayList<>();
    }
    
    @Setup(Level.Iteration)
    @Override
    public void setupIteration() {
        super.setupIteration();
        smallList = getPopulatedList(new ArrayList<>(), SMALL_SIZE);
        mediumList = getPopulatedList(new ArrayList<>(), MEDIUM_SIZE);
        largeList = getPopulatedList(new ArrayList<>(), LARGE_SIZE);
    }
    
    // ==================== READ OPERATIONS ====================
    
    @Benchmark
    public void readSmall_RandomAccess(Blackhole bh) {
        int index = getRandomIndex(SMALL_SIZE);
        bh.consume(smallList.get(index));
    }
    
    @Benchmark
    public void readMedium_RandomAccess(Blackhole bh) {
        int index = getRandomIndex(MEDIUM_SIZE);
        bh.consume(mediumList.get(index));
    }
    
    @Benchmark
    public void readLarge_RandomAccess(Blackhole bh) {
        int index = getRandomIndex(LARGE_SIZE);
        bh.consume(largeList.get(index));
    }
    
    @Benchmark
    public void readSmall_SequentialAccess(Blackhole bh) {
        for (int i = 0; i < SMALL_SIZE; i++) {
            bh.consume(smallList.get(i));
        }
    }
    
    @Benchmark
    public void readMedium_SequentialAccess(Blackhole bh) {
        for (int i = 0; i < MEDIUM_SIZE; i++) {
            bh.consume(mediumList.get(i));
        }
    }
    
    @Benchmark
    public void readLarge_SequentialAccess(Blackhole bh) {
        for (int i = 0; i < LARGE_SIZE; i++) {
            bh.consume(largeList.get(i));
        }
    }
    
    @Benchmark
    public void containsSmall(Blackhole bh) {
        int value = getRandomValue() % SMALL_SIZE;
        bh.consume(smallList.contains(value));
    }
    
    @Benchmark
    public void containsMedium(Blackhole bh) {
        int value = getRandomValue() % MEDIUM_SIZE;
        bh.consume(mediumList.contains(value));
    }
    
    @Benchmark
    public void containsLarge(Blackhole bh) {
        int value = getRandomValue() % LARGE_SIZE;
        bh.consume(largeList.contains(value));
    }
    
    // ==================== WRITE OPERATIONS ====================
    
    @Benchmark
    public void writeSmall_Append(Blackhole bh) {
        bh.consume(smallList.add(getRandomValue()));
    }
    
    @Benchmark
    public void writeMedium_Append(Blackhole bh) {
        bh.consume(mediumList.add(getRandomValue()));
    }
    
    @Benchmark
    public void writeLarge_Append(Blackhole bh) {
        bh.consume(largeList.add(getRandomValue()));
    }
    
    @Benchmark
    public void writeSmall_InsertHead(Blackhole bh) {
        smallList.add(0, getRandomValue());
        bh.consume(smallList.size());
        smallList.remove(0); // Reset for next iteration
    }
    
    @Benchmark
    public void writeMedium_InsertHead(Blackhole bh) {
        mediumList.add(0, getRandomValue());
        bh.consume(mediumList.size());
        mediumList.remove(0);
    }
    
    @Benchmark
    public void writeLarge_InsertHead(Blackhole bh) {
        largeList.add(0, getRandomValue());
        bh.consume(largeList.size());
        largeList.remove(0);
    }
    
    @Benchmark
    public void writeSmall_InsertMiddle(Blackhole bh) {
        int index = getRandomIndex(SMALL_SIZE);
        smallList.add(index, getRandomValue());
        bh.consume(smallList.size());
        smallList.remove(index);
    }
    
    @Benchmark
    public void writeMedium_InsertMiddle(Blackhole bh) {
        int index = getRandomIndex(MEDIUM_SIZE);
        mediumList.add(index, getRandomValue());
        bh.consume(mediumList.size());
        mediumList.remove(index);
    }
    
    @Benchmark
    public void writeLarge_InsertMiddle(Blackhole bh) {
        int index = getRandomIndex(LARGE_SIZE);
        largeList.add(index, getRandomValue());
        bh.consume(largeList.size());
        largeList.remove(index);
    }
    
    // ==================== REMOVE OPERATIONS ====================
    
    @Benchmark
    public void removeSmall_Head(Blackhole bh) {
        smallList.add(getRandomValue());
        bh.consume(smallList.remove(0));
    }
    
    @Benchmark
    public void removeMedium_Head(Blackhole bh) {
        mediumList.add(getRandomValue());
        bh.consume(mediumList.remove(0));
    }
    
    @Benchmark
    public void removeLarge_Head(Blackhole bh) {
        largeList.add(getRandomValue());
        bh.consume(largeList.remove(0));
    }
    
    @Benchmark
    public void removeSmall_Random(Blackhole bh) {
        int index = getRandomIndex(SMALL_SIZE);
        bh.consume(smallList.remove(index));
    }
    
    @Benchmark
    public void removeMedium_Random(Blackhole bh) {
        int index = getRandomIndex(MEDIUM_SIZE);
        bh.consume(mediumList.remove(index));
    }
    
    @Benchmark
    public void removeLarge_Random(Blackhole bh) {
        int index = getRandomIndex(LARGE_SIZE);
        bh.consume(largeList.remove(index));
    }
}
