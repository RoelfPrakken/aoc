package com.aoc;

import java.util.List;

public abstract class Day {
    protected final int dayNumber;
    protected final int year;
    protected final List<String> input;
    protected final List<String> exampleInput;

    /** Teruggegeven door improvedPart1/2 zolang er (nog) geen verbeterde versie is. */
    protected static final Object NOT_IMPLEMENTED = new Object();

    private record Timed(Object result, long nanos) {
    }

    /** Resultaat van een benchmark van een versie van een part. */
    private record BenchResult(Object result, long minimumNanos, long maximumNanos, long medianNanos,
            double averageNanos, long iterations) {
    }

    /**
     * Elke uitkomst uit de benchmark wordt hierin verwerkt, zodat de JIT de
     * aanroepen niet als overbodig kan wegoptimaliseren (dead code elimination).
     */
    private static volatile long benchmarkSink;

    // resultaten van de laatste run() op de echte input, om improved() mee te vergelijken
    private Timed initialPart1;
    private Timed initialPart2;

    static {
        new java.io.File("logs").mkdirs();
    }

    public Day(int dayNumber, int year) {
        this.dayNumber = dayNumber;
        this.year = year;
        this.input = InputReader.readInput(dayNumber, year);
        // Attempt to read example, but don't fail if it doesn't exist (optional)
        List<String> ex = null;
        try {
            ex = InputReader.readExample(dayNumber, year);
        } catch (Exception e) {
            // ignore
        }
        this.exampleInput = ex;
    }

    public abstract Object part1(List<String> input);

    public abstract Object part2(List<String> input);

    public Object improvedPart1(List<String> input) {
        return NOT_IMPLEMENTED;
    }

    public Object improvedPart2(List<String> input) {
        return NOT_IMPLEMENTED;
    }

    /**
     * Niet meer gebruikt: de warmup op het voorbeeld is vervangen door de warmup
     * op de echte input in bench(). Blijft bestaan omdat de 2025-dagen hem overriden.
     */
    @Deprecated
    public boolean shouldWarmup() {
        return false;
    }

    /**
     * Meettijd per versie in bench(); aan te passen met -DbenchMs=... Het eerste
     * vijfde deel daarvan draait als warmup op de echte input en telt niet mee.
     */
    protected long benchMillis() {
        return Long.getLong("benchMs", 2_000L);
    }

    /** Draait part1 en part2 een keer op de echte input en print antwoord en tijd. */
    public void run() {
        System.out.println("--- Day " + dayNumber + " ---");
        initialPart1 = runPart("Part 1", this::part1, input);
        initialPart2 = runPart("Part 2", this::part2, input);
    }

    /**
     * Draait de verbeterde versies op de echte input en vergelijkt uitkomst en
     * tijd met de initiele versie uit de laatste run().
     */
    public void improved() {
        Timed p1 = time(this::improvedPart1, input);
        Timed p2 = time(this::improvedPart2, input);
        if (p1.result() == NOT_IMPLEMENTED && p2.result() == NOT_IMPLEMENTED) {
            System.out.println("(no improved version for Day " + dayNumber + ")");
            return;
        }
        System.out.println("--- Day " + dayNumber + " (Improved) ---");
        printImproved("Part 1", p1, initialPart1);
        printImproved("Part 2", p2, initialPart2);
    }

    private void printImproved(String name, Timed improved, Timed initial) {
        if (improved.result() == NOT_IMPLEMENTED) {
            System.out.println(name + ": not implemented");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(name).append(": ").append(improved.result())
                .append(" (").append(millis(improved.nanos())).append(" ms)");
        if (initial != null) {
            // vergelijk als tekst, zodat bijv. Integer 42 en Long 42 als gelijk tellen
            boolean same = String.valueOf(improved.result()).equals(String.valueOf(initial.result()));
            sb.append(same ? "  OK" : "  MISMATCH (initial: " + initial.result() + ")");
            double factor = (double) initial.nanos() / Math.max(1, improved.nanos());
            sb.append(factor >= 1
                    ? String.format("  %.1fx faster", factor)
                    : String.format("  %.1fx slower", 1 / factor));
        }
        System.out.println(sb);
    }

    public void runExample() {
        if (exampleInput == null) {
            System.out.println("No example input found for Day " + dayNumber);
            return;
        }
        System.out.println("--- Day " + dayNumber + " (Example) ---");
        runPart("Part 1", this::part1, exampleInput);
        runPart("Part 2", this::part2, exampleInput);
        System.out.println();
    }

    /**
     * Om het antwoord te vinden: voorbeeld, echte input en (als die er is) de
     * verbeterde versie, elk een keer. Tijden zijn van een koude JVM en dus alleen
     * indicatief; voor een eerlijke snelheidsvergelijking gebruik je bench().
     */
    public void runAll() {
        runExample();
        run();
        improved();
    }

    /**
     * Om te optimaliseren: meet per part de verbeterde versie (of de reguliere als
     * er geen verbeterde is) benchMillis() lang herhaaldelijk op de echte input,
     * met eerst een warmup op diezelfde input, en print min, max, mediaan,
     * gemiddelde tijd per iteratie en het aantal iteraties.
     */
    public void bench() {
        System.out.println("--- Day " + dayNumber + " (Benchmark, " + benchMillis() + " ms per part) ---");
        System.out.println(String.format(BENCH_HEADER_FORMAT, "", "min", "max", "median", "avg", "iterations"));
        benchmarkPart("Part 1", this::part1, this::improvedPart1);
        benchmarkPart("Part 2", this::part2, this::improvedPart2);
    }

    /** Meet de verbeterde versie als die bestaat, anders de reguliere. */
    private void benchmarkPart(String name, java.util.function.Function<List<String>, Object> regular,
            java.util.function.Function<List<String>, Object> improved) {
        boolean hasImproved = improved.apply(input) != NOT_IMPLEMENTED;
        benchmark(hasImproved ? name + " improved" : name, hasImproved ? improved : regular);
    }

    private void benchmark(String name, java.util.function.Function<List<String>, Object> partMethod) {
        long totalNanos = benchMillis() * 1_000_000L;
        long warmupNanos = totalNanos / 5;
        long measureNanos = totalNanos - warmupNanos;

        try {
            // warmup op de echte input, zodat de JIT met het juiste profiel compileert
            long warmupStart = System.nanoTime();
            while (System.nanoTime() - warmupStart < warmupNanos) {
                benchmarkSink ^= java.util.Objects.hashCode(partMethod.apply(input));
            }

            long[] iterationNanos = new long[1024];
            long iterations = 0;
            Object result = null;
            long measureStart = System.nanoTime();
            long now = measureStart;
            while (now - measureStart < measureNanos) {
                long iterationStart = now;
                result = partMethod.apply(input);
                now = System.nanoTime();
                benchmarkSink ^= java.util.Objects.hashCode(result);
                if (iterations == iterationNanos.length) {
                    iterationNanos = java.util.Arrays.copyOf(iterationNanos, iterationNanos.length * 2);
                }
                iterationNanos[(int) iterations++] = now - iterationStart;
            }

            long[] measured = java.util.Arrays.copyOf(iterationNanos, (int) iterations);
            java.util.Arrays.sort(measured);
            BenchResult bench = new BenchResult(result,
                    measured[0],
                    measured[measured.length - 1],
                    measured[measured.length / 2],
                    (double) (now - measureStart) / iterations,
                    iterations);
            printBench(name, bench);
        } catch (RuntimeException e) {
            System.out.println(name + ": aborted: " + e);
        }
    }

    /** Kolommen: versie, min, max, median, avg (elk met eenheid) en iterations. */
    private static final String BENCH_ROW_FORMAT = "%-16s %12.4f ms %12.4f ms %12.4f ms %12.4f ms %,14d";
    private static final String BENCH_HEADER_FORMAT = "%-16s %15s %15s %15s %15s %14s";

    private static void printBench(String name, BenchResult bench) {
        System.out.println(String.format(BENCH_ROW_FORMAT, name,
                millis(bench.minimumNanos()), millis(bench.maximumNanos()), millis(bench.medianNanos()),
                bench.averageNanos() / 1_000_000.0, bench.iterations()));
    }

    private Timed runPart(String name, java.util.function.Function<List<String>, Object> partMethod,
            List<String> input) {
        Timed t = time(partMethod, input);
        System.out.println(name + ": " + t.result() + " (" + millis(t.nanos()) + " ms)");
        return t;
    }

    private static Timed time(java.util.function.Function<List<String>, Object> partMethod, List<String> input) {
        long start = System.nanoTime();
        Object result = partMethod.apply(input);
        return new Timed(result, System.nanoTime() - start);
    }

    private static double millis(long nanos) {
        return nanos / 1_000_000.0;
    }
}
