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
     * Warmup staat standaard aan. Override met {@code return false} om hem voor
     * een dag uit te zetten, of start met {@code -Dwarmup=false} om hem overal uit
     * te zetten.
     */
    public boolean shouldWarmup() {
        return true;
    }

    /** Hoe lang de warmup duurt; aan te passen met -DwarmupMs=... */
    protected long warmupMillis() {
        return Long.getLong("warmupMs", 2_000L);
    }

    public void run() {
        warmup();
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

    /**
     * Draait part1 en part2 herhaaldelijk op het voorbeeld, zodat de JIT de code
     * al gecompileerd heeft voordat de echte input getimed wordt.
     */
    public void warmup() {
        if (!shouldWarmup() || "false".equalsIgnoreCase(System.getProperty("warmup"))) {
            return;
        }
        if (exampleInput == null || exampleInput.isEmpty()) {
            System.out.println("Warmup skipped: no example input for Day " + dayNumber);
            return;
        }
        long durationNanos = warmupMillis() * 1_000_000L;
        System.out.print("Warming up (" + warmupMillis() + " ms)... ");
        long start = System.nanoTime();
        int iterations = 0;
        try {
            while (System.nanoTime() - start < durationNanos) {
                part1(exampleInput);
                part2(exampleInput);
                improvedPart1(exampleInput);
                improvedPart2(exampleInput);
                iterations++;
            }
        } catch (RuntimeException e) {
            System.out.println("aborted after " + iterations + " iterations: " + e);
            return;
        }
        System.out.println("done (" + iterations + " iterations)");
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

    public void runAll() {
        runExample();
        run();
        improved();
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
