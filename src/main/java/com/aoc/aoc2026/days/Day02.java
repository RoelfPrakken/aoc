package com.aoc.aoc2026.days;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.aoc.Day;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Day02 extends Day {

    private static final String COLORS = "roygbv";

    public Day02() {
        super(2, 2026);
    }

    @Override
    public Object part1(List<String> input) {
        if (input == null || input.isEmpty()) {
            return "No input";
        }
        // TODO
        return calculateDistance(input.getFirst());
    }

    @Override
    public Object part2(List<String> input) {
        if (input == null || input.isEmpty()) {
            return "No input";
        }
        // TODO
        return calculateMaximumDistance(input.getFirst());
    }

    // ---- Verbeterde versie: lookup-tabellen en int-arrays in plaats van indexOf en Map ----

    private static final int COLOR_COUNT = COLORS.length();
    private static final int FULL_CIRCLE = COLOR_COUNT;

    /** Kleurteken -> positie in de kring (r=0, o=1, ..., v=5). */
    private static final int[] COLOR_INDEX_BY_CHAR = new int[128];

    /** Afstand van kleur 'from' naar kleur 'to', opgezocht als DISTANCE_TABLE[from * COLOR_COUNT + to]. */
    private static final int[] DISTANCE_TABLE = new int[COLOR_COUNT * COLOR_COUNT];

    static {
        for (int colorIndex = 0; colorIndex < COLOR_COUNT; colorIndex++) {
            COLOR_INDEX_BY_CHAR[COLORS.charAt(colorIndex)] = colorIndex;
        }
        for (int fromColor = 0; fromColor < COLOR_COUNT; fromColor++) {
            for (int toColor = 0; toColor < COLOR_COUNT; toColor++) {
                int stepsForward = (toColor - fromColor + COLOR_COUNT) % COLOR_COUNT;
                DISTANCE_TABLE[fromColor * COLOR_COUNT + toColor] = stepsForward == 0 ? FULL_CIRCLE : stepsForward;
            }
        }
    }

    private static int lookupDistance(final int fromColor, final int toColor) {
        return DISTANCE_TABLE[fromColor * COLOR_COUNT + toColor];
    }

    @Override
    public Object improvedPart1(List<String> input) {
        if (input == null || input.isEmpty()) {
            return "No input";
        }
        final String program = input.getFirst();

        int currentColor = COLOR_INDEX_BY_CHAR['r'];
        long totalDistance = 0;

        for (int position = 0; position < program.length(); position++) {
            int targetColor = COLOR_INDEX_BY_CHAR[program.charAt(position)];
            totalDistance += lookupDistance(currentColor, targetColor);
            currentColor = targetColor;
        }
        return totalDistance;
    }

    @Override
    public Object improvedPart2(List<String> input) {
        if (input == null || input.isEmpty()) {
            return "No input";
        }
        final String program = input.getFirst();

        int[] remainingPerColor = new int[COLOR_COUNT];
        for (int position = 0; position < program.length(); position++) {
            remainingPerColor[COLOR_INDEX_BY_CHAR[program.charAt(position)]]++;
        }

        int currentColor = COLOR_INDEX_BY_CHAR['r'];
        long totalDistance = 0;

        // Dezelfde kleur opnieuw kost een volle ronde (de maximale afstand). Zodra de
        // greedy een kleur kiest, kiest hij die dus steeds opnieuw tot hij op is. Daarom
        // handelen we per gekozen kleur alle exemplaren in een keer af
        while (true) {
            int bestColor = -1;
            int bestDistance = -1;

            for (int candidateColor = 0; candidateColor < COLOR_COUNT; candidateColor++) {
                if (remainingPerColor[candidateColor] == 0) {
                    continue;
                }
                int candidateDistance = lookupDistance(currentColor, candidateColor);
                if (candidateDistance > bestDistance) {
                    bestDistance = candidateDistance;
                    bestColor = candidateColor;
                }
            }

            if (bestColor < 0) {
                break; // alle kleuren gebruikt
            }

            int repeatsAfterFirst = remainingPerColor[bestColor] - 1;
            totalDistance += bestDistance + (long) FULL_CIRCLE * repeatsAfterFirst;

            remainingPerColor[bestColor] = 0;
            currentColor = bestColor;
        }
        return totalDistance;
    }

    static void main(String[] args) {
        Day02 day = new Day02();
        day.runAll();
        day.bench();
    }

    public static long calculateDistance(final String program) {
        char current = 'r';
        long totalDistance = 0;

        for (char instruction : program.toCharArray()) {
            totalDistance += distance(current, instruction);
            current = instruction;
        }

        return totalDistance;
    }

    private static int distance(final char current, final char target) {
        int from = COLORS.indexOf(current);
        int to = COLORS.indexOf(target);

        int diff = Math.floorMod(to - from, 6);
        return diff == 0 ? 6 : diff;
    }

    private static Map<Character, Integer> createCounts(final String program) {

        Map<Character, Integer> counts = new HashMap<>();

        for (char color : COLORS.toCharArray()) {
            counts.put(color, 0);
        }

        for (char color : program.toCharArray()) {
            counts.merge(color, 1, Integer::sum);
        }

        return counts;
    }

    private static char chooseBestColor(final char current, final Map<Character, Integer> counts) {

        char bestColor = 0;
        int bestDistance = -1;

        for (char color : COLORS.toCharArray()) {
            if (counts.get(color) <= 0) {
                continue;
            }

            int candidateDistance = distance(current, color);

            if (candidateDistance > bestDistance) {
                bestDistance = candidateDistance;
                bestColor = color;
            }
        }

        return bestColor;
    }

    private static void decreaseCount(final char color, final Map<Character, Integer> counts) {

        counts.computeIfPresent(color, (k, v) -> v - 1);
    }

    public static long calculateMaximumDistance(final String program) {
        Map<Character, Integer> counts = createCounts(program);

        char current = 'r';
        long totalDistance = 0;

        for (int i = 0; i < program.length(); i++) {
            char next = chooseBestColor(current, counts);

            totalDistance += distance(current, next);

            decreaseCount(next, counts);
            current = next;
        }

        return totalDistance;
    }
}
