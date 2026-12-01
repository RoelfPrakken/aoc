package com.aoc;

import java.lang.reflect.Constructor;

public class Main {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Please specify the day to run (e.g., 1) and optionally the year (default 2026).");
            return;
        }

        int day = Integer.parseInt(args[0]);
        int year = args.length > 1 ? Integer.parseInt(args[1]) : 2026;
        try {
            String className = String.format("com.aoc.aoc%d.days.Day%02d", year, day);
            Class<?> clazz = Class.forName(className);
            Constructor<?> constructor = clazz.getConstructor();
            Day dayInstance = (Day) constructor.newInstance();
            dayInstance.run();
        } catch (ClassNotFoundException e) {
            System.err.println("Day " + day + " (" + year + ") not implemented yet.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
