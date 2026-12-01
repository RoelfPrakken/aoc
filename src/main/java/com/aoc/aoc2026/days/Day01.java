package com.aoc.aoc2026.days;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.aoc.Day;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Day01 extends Day {

    public Day01() {
        super(1, 2026);
    }

    @Override
    public Object part1(List<String> input) {
        if (input == null || input.isEmpty()) {
            return "No input";
        }
        List<Long> top3 = getTop3(input);
        return top3.get(0) * top3.get(1) * top3.get(2);
    }

    private static List<Long> getTop3(List<String> input) {
        Map<Long, Long> ids = new HashMap<>();

        for (String line: input) {
            Long id = Long.valueOf(line);
            if (ids.containsKey(id)) {
                ids.compute(id, (k, current) -> current + 1);
            } else {
                ids.put(id, 1L);
            }
        }

        return ids.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(3)
                .map(Map.Entry::getKey)
                .toList();
    }

    private static List<Long> getBottom3(List<String> input) {
        Map<Long, Long> ids = new HashMap<>();

        for (String line: input) {
            Long id = Long.valueOf(line);
            if (ids.containsKey(id)) {
                ids.compute(id, (k, current) -> current + 1);
            } else {
                ids.put(id, 1L);
            }
        }

        return ids.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue())
                .limit(3)
                .map(Map.Entry::getKey)
                .toList();
    }

    @Override
    public Object part2(List<String> input) {
        if (input == null || input.isEmpty()) {
            return "No input";
        }

        List<Long> top3 = getBottom3(input);
        return top3.get(0) * top3.get(1) * top3.get(2);

    }

    @Override
    public Object improvedPart1(List<String> input) {
        if (input == null || input.isEmpty()) {
            return "No input";
        }
        int[] counts = countIds(input);
        int[] top3 = selectThree(counts, true);
        return (long) top3[0] * top3[1] * top3[2];
    }

    @Override
    public Object improvedPart2(List<String> input) {
        if (input == null || input.isEmpty()) {
            return "No input";
        }
        int[] counts = countIds(input);
        int[] bottom3 = selectThree(counts, false);
        return (long) bottom3[0] * bottom3[1] * bottom3[2];
    }

    /**
     * Telt de frequentie per id in een array waarbij het id de index is.
     * Werkt omdat de id's klein en niet-negatief zijn (hier 3-cijferig).
     */
    private static int[] countIds(List<String> input) {
        int[] counts = new int[1000];
        for (String line : input) {
            if (line.isEmpty()) {
                continue;
            }
            int id = 0;
            for (int i = 0; i < line.length(); i++) {
                id = id * 10 + (line.charAt(i) - '0');
            }
            counts[id]++;
        }
        return counts;
    }

    /**
     * Zoekt in een enkele doorloop de drie id's met de hoogste (most = true) of
     * laagste (most = false) frequentie. Id's die niet voorkomen tellen niet mee.
     * Bij gelijke frequentie wint het laagste id.
     */
    private static int[] selectThree(int[] counts, boolean most) {
        int a = -1, b = -1, c = -1; // a = beste, c = derde
        for (int id = 0; id < counts.length; id++) {
            int n = counts[id];
            if (n == 0) {
                continue;
            }
            if (a < 0 || better(n, counts[a], most)) {
                c = b;
                b = a;
                a = id;
            } else if (b < 0 || better(n, counts[b], most)) {
                c = b;
                b = id;
            } else if (c < 0 || better(n, counts[c], most)) {
                c = id;
            }
        }
        return new int[] { a, b, c };
    }

    private static boolean better(int n, int current, boolean most) {
        return most ? n > current : n < current;
    }

    static void main(String[] args) {
        Day01 day = new Day01();

        day.runAll();
    }
}
