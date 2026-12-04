package com.aoc.aoc2026.days;

import java.util.List;

import com.aoc.Day;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Day04 extends Day {

    public Day04() {
        super(4, 2026);
    }

    @Override
    public Object part1(List<String> input) {
        if (input == null || input.isEmpty()) {
            return "No input";
        }
        long sum = 0;
        for (String line: input) {
            sum += findMinimumPatternLength(line);
        }
        return sum;
    }

    @Override
    public Object part2(List<String> input) {
        if (input == null || input.isEmpty()) {
            return "No input";
        }

        return findMinimumPatternLength(String.join("", input));
    }

    @Override
    public Object improvedPart1(List<String> input) {
        return NOT_IMPLEMENTED;
    }

    @Override
    public Object improvedPart2(List<String> input) {
        return NOT_IMPLEMENTED;
    }

    static void main(String[] args) {
        Day04 day = new Day04();
        day.runAll();
        day.bench();
    }

    private long findMinimumPatternLength(String barcode) {
        int length = barcode.length();
        for (int patternLength = 1; patternLength < length; patternLength++) {
            if (isRepeatableGivenLength(barcode, patternLength)) {
                return patternLength;
            }
        }
        return barcode.length();
    }

    private boolean isRepeatableGivenLength(String barcode, int patternLength) {
        char[] pattern = new char[patternLength];

        int length = barcode.length();

        for (int index = 0; index < length; index++) {
            char color = barcode.charAt(index);

            if (color == '?') continue;

            int positionInPattern = index % patternLength;

            if (pattern[positionInPattern] == '\0') {
                pattern[positionInPattern] = color;
                continue;
            }

            if (pattern[positionInPattern] != color) {
                return false;
            }
        }
        return true;
    }
}
