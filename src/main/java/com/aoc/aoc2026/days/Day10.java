package com.aoc.aoc2026.days;

import java.util.List;

import com.aoc.Day;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Day10 extends Day {

    public Day10() {
        super(10, 2026);
    }

    @Override
    public Object part1(List<String> input) {
        if (input == null || input.isEmpty()) {
            return "No input";
        }
        // TODO
        return null;
    }

    @Override
    public Object part2(List<String> input) {
        if (input == null || input.isEmpty()) {
            return "No input";
        }
        // TODO
        return null;
    }

    @Override
    public Object improvedPart1(List<String> input) {
        return NOT_IMPLEMENTED;
    }

    @Override
    public Object improvedPart2(List<String> input) {
        return NOT_IMPLEMENTED;
    }

    public static void main(String[] args) {
        Day10 day = new Day10();
        day.runAll();
    }
}
