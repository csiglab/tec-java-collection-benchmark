package com.tec.benchmark;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Benchmark for latency analysis using AverageTime mode.
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 30, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 10, time = 60, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@State(Scope.Benchmark)
public class LatencyBenchmark {
    
    private static final int SMALL_SIZE = 100;
    private static final int MEDIUM_SIZE = 10000;
    private static final int LARGE_SIZE = 1000000;
    
    private List<Integer> arrayListSmall;
    private List<Integer> arrayListMedium;
    private List<Integer> arrayListLarge;
    
    private List<Integer> linkedListSmall;
    private List<Integer> linkedListMedium;
    private List<Integer> linkedListLarge;
    
    private List<Integer> syncArrayListSmall;
    private List<Integer> syncArrayListMedium;
    private List<Integer> syncArrayListLarge;
    
    private java.util.Random random;
    
    @Setup(Level.Trial)
    public void setupTrial() {
        random = new java.util.Random(42);
        
        arrayListSmall = getPopulatedList(new ArrayList<>(), SMALL_SIZE);
        arrayListMedium = getPopulatedList(new ArrayList<>(), MEDIUM_SIZE);
        arrayListLarge = getPopulatedList(new ArrayList<>(), LARGE_SIZE);
        
        linkedListSmall = getPopulatedList(new LinkedList<>(), SMALL_SIZE);
        linkedListMedium = getPopulatedList(new LinkedList<>(), MEDIUM_SIZE);
        linkedListLarge = getPopulatedList(new LinkedList<>(), LARGE_SIZE);
        
        syncArrayListSmall = Collections.synchronizedList(getPopulatedList(new ArrayList<>(), SMALL_SIZE));
        syncArrayListMedium = Collections.synchronizedList(getPopulatedList(new ArrayList<>(), MEDIUM_SIZE));
        syncArrayListLarge = Collections.synchronizedList(getPopulatedList(new ArrayList<>(), LARGE_SIZE));
    }
    
    @Setup(Level.Iteration)
    public void setupIteration() {
        random = new java.util.Random(42);
    }
    
    private List<Integer> getPopulatedList(List<Integer> list, int size) {
        list.clear();
        for (int i = 0; i < size; i++) {
            list.add(i);
        }
        return list;
    }
    
    // ==================== RANDOM ACCESS LATENCY ====================
    
    @Benchmark
    public void arrayList_randomAccess_Small(Blackhole bh) {
        int index = random.nextInt(SMALL_SIZE);
        bh.consume(arrayListSmall.get(index));
    }
    
    @Benchmark
    public void arrayList_randomAccess_Medium(Blackhole bh) {
        int index = random.nextInt(MEDIUM_SIZE);
        bh.consume(arrayListMedium.get(index));
    }
    
    @Benchmark
    public void arrayList_randomAccess_Large(Blackhole bh) {
        int index = random.nextInt(LARGE_SIZE);
        bh.consume(arrayListLarge.get(index));
    }
    
    @Benchmark
    public void linkedList_randomAccess_Small(Blackhole bh) {
        int index = random.nextInt(SMALL_SIZE);
        bh.consume(linkedListSmall.get(index));
    }
    
    @Benchmark
    public void linkedList_randomAccess_Medium(Blackhole bh) {
        int index = random.nextInt(MEDIUM_SIZE);
        bh.consume(linkedListMedium.get(index));
    }
    
    @Benchmark
    public void linkedList_randomAccess_Large(Blackhole bh) {
        int index = random.nextInt(LARGE_SIZE);
        bh.consume(linkedListLarge.get(index));
    }
    
    @Benchmark
    public void syncArrayList_randomAccess_Small(Blackhole bh) {
        int index = random.nextInt(SMALL_SIZE);
        bh.consume(syncArrayListSmall.get(index));
    }
    
    @Benchmark
    public void syncArrayList_randomAccess_Medium(Blackhole bh) {
        int index = random.nextInt(MEDIUM_SIZE);
        bh.consume(syncArrayListMedium.get(index));
    }
    
    @Benchmark
    public void syncArrayList_randomAccess_Large(Blackhole bh) {
        int index = random.nextInt(LARGE_SIZE);
        bh.consume(syncArrayListLarge.get(index));
    }
    
    // ==================== CONTAINS LATENCY ====================
    
    @Benchmark
    public void arrayList_contains_Small(Blackhole bh) {
        int value = random.nextInt(SMALL_SIZE);
        bh.consume(arrayListSmall.contains(value));
    }
    
    @Benchmark
    public void arrayList_contains_Medium(Blackhole bh) {
        int value = random.nextInt(MEDIUM_SIZE);
        bh.consume(arrayListMedium.contains(value));
    }
    
    @Benchmark
    public void arrayList_contains_Large(Blackhole bh) {
        int value = random.nextInt(LARGE_SIZE);
        bh.consume(arrayListLarge.contains(value));
    }
    
    @Benchmark
    public void linkedList_contains_Small(Blackhole bh) {
        int value = random.nextInt(SMALL_SIZE);
        bh.consume(linkedListSmall.contains(value));
    }
    
    @Benchmark
    public void linkedList_contains_Medium(Blackhole bh) {
        int value = random.nextInt(MEDIUM_SIZE);
        bh.consume(linkedListMedium.contains(value));
    }
    
    @Benchmark
    public void linkedList_contains_Large(Blackhole bh) {
        int value = random.nextInt(LARGE_SIZE);
        bh.consume(linkedListLarge.contains(value));
    }
    
    // ==================== INSERT HEAD LATENCY ====================
    
    @Benchmark
    public void arrayList_insertHead_Small(Blackhole bh) {
        arrayListSmall.add(0, random.nextInt());
        bh.consume(arrayListSmall.size());
        arrayListSmall.remove(0);
    }
    
    @Benchmark
    public void arrayList_insertHead_Medium(Blackhole bh) {
        arrayListMedium.add(0, random.nextInt());
        bh.consume(arrayListMedium.size());
        arrayListMedium.remove(0);
    }
    
    @Benchmark
    public void arrayList_insertHead_Large(Blackhole bh) {
        arrayListLarge.add(0, random.nextInt());
        bh.consume(arrayListLarge.size());
        arrayListLarge.remove(0);
    }
    
    @Benchmark
    public void linkedList_insertHead_Small(Blackhole bh) {
        linkedListSmall.add(0, random.nextInt());
        bh.consume(linkedListSmall.size());
        linkedListSmall.remove(0);
    }
    
    @Benchmark
    public void linkedList_insertHead_Medium(Blackhole bh) {
        linkedListMedium.add(0, random.nextInt());
        bh.consume(linkedListMedium.size());
        linkedListMedium.remove(0);
    }
    
    @Benchmark
    public void linkedList_insertHead_Large(Blackhole bh) {
        linkedListLarge.add(0, random.nextInt());
        bh.consume(linkedListLarge.size());
        linkedListLarge.remove(0);
    }
    
    @Benchmark
    public void syncArrayList_insertHead_Small(Blackhole bh) {
        syncArrayListSmall.add(0, random.nextInt());
        bh.consume(syncArrayListSmall.size());
        syncArrayListSmall.remove(0);
    }
    
    @Benchmark
    public void syncArrayList_insertHead_Medium(Blackhole bh) {
        syncArrayListMedium.add(0, random.nextInt());
        bh.consume(syncArrayListMedium.size());
        syncArrayListMedium.remove(0);
    }
    
    @Benchmark
    public void syncArrayList_insertHead_Large(Blackhole bh) {
        syncArrayListLarge.add(0, random.nextInt());
        bh.consume(syncArrayListLarge.size());
        syncArrayListLarge.remove(0);
    }
}
