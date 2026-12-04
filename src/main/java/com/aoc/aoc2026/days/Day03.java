package com.aoc.aoc2026.days;

import java.util.List;

import com.aoc.Day;
import com.aoc.aoc2026.util.Grid;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Day03 extends Day {

    private static final char TREE = '#';

    public Day03() {
        super(3, 2026);
    }

    @Override
    public Object part1(List<String> input) {
        if (input == null || input.isEmpty()) {
            return "No input";
        }
        return countGridAlignedSquares(new Grid(input));
    }

    /**
     * Telt vierkanten met bomen op alle vier de hoeken. Elk vierkant wordt geteld
     * vanuit zijn bovenzijde: twee bomen op dezelfde rij leggen de zijde vast
     * (verschil in kolom), daarna hoeven alleen de twee hoeken op de onderste rij
     * nog gecontroleerd te worden.
     */
    private static long countGridAlignedSquares(final Grid forest) {
        long squareCount = 0;

        for (int topRow = 0; topRow < forest.getHeight(); topRow++) {
            int[] treeColumns = forest.columnsWith(topRow, TREE);

            for (int leftIndex = 0; leftIndex < treeColumns.length; leftIndex++) {
                int leftColumn = treeColumns[leftIndex];

                for (int rightIndex = leftIndex + 1; rightIndex < treeColumns.length; rightIndex++) {
                    int rightColumn = treeColumns[rightIndex];
                    int sideLength = rightColumn - leftColumn;
                    int bottomRow = topRow + sideLength;

                    if (bottomRow >= forest.getHeight()) {
                        break; // kolommen lopen op, dus verder naar rechts wordt de zijde alleen groter
                    }
                    if (forest.is(leftColumn, bottomRow, TREE) && forest.is(rightColumn, bottomRow, TREE)) {
                        squareCount++;
                    }
                }
            }
        }
        return squareCount;
    }

    @Override
    public Object part2(List<String> input) {
        if (input == null || input.isEmpty()) {
            return "No input";
        }

        return countSquaresAtAnyRotation(new Grid(input));
    }

    /**
     * Telt vierkanten in elke draaiing. Een vierkant heeft vier zijdes; loop je ze
     * rond in dezelfde draairichting, dan wijst er precies een "naar rechts en
     * niet omhoog" (dx > 0, dy >= 0). Alleen vanuit die zijde (van boom A naar
     * boom B) tellen we het vierkant: de andere twee hoeken liggen dan op A en B
     * plus de zijde 90 graden gedraaid, (dx, dy) -> (-dy, dx). Zo telt elk vierkant
     * precies een keer.
     */
    private static long countSquaresAtAnyRotation(final Grid forest) {
        // boomposities in leesvolgorde: rij voor rij, binnen een rij van links naar rechts
        int treeCount = (int) forest.count(TREE);
        int[] treeX = new int[treeCount];
        int[] treeY = new int[treeCount];
        int filled = 0;
        for (int row = 0; row < forest.getHeight(); row++) {
            for (int column : forest.columnsWith(row, TREE)) {
                treeX[filled] = column;
                treeY[filled] = row;
                filled++;
            }
        }

        long squareCount = 0;

        for (int first = 0; first < treeCount; first++) {
            int firstX = treeX[first];
            int firstY = treeY[first];

            // door de leesvolgorde ligt elke latere boom op dezelfde rij rechts (dy = 0, dx > 0)
            // of op een lagere rij (dy > 0): de richting dy >= 0 is dus al gegarandeerd
            for (int second = first + 1; second < treeCount; second++) {
                int deltaX = treeX[second] - firstX;
                int deltaY = treeY[second] - firstY;

                if (deltaY > firstX) {
                    break; // derde hoek zou links buiten het raster vallen, en dy groeit alleen nog
                }
                if (deltaX <= 0) {
                    continue; // alleen zijdes die naar rechts wijzen
                }

                // coördinaten van 3e en 4e punten bepalen
                // zijde 90 graden gedraaid: (deltaX, deltaY) -> (-deltaY, deltaX)
                int thirdX = treeX[second] - deltaY;
                int thirdY = treeY[second] + deltaX;
                int fourthX = firstX - deltaY;
                int fourthY = firstY + deltaX;

                if (thirdY >= forest.getHeight()) {
                    continue; // onderkant valt buiten het raster (fourthY ligt nooit lager dan thirdY)
                }
                if (forest.is(thirdX, thirdY, TREE) && forest.is(fourthX, fourthY, TREE)) {
                    squareCount++;
                }
            }
        }
        return squareCount;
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
        Day03 day = new Day03();
        day.runAll();
        day.bench();

    }
}
