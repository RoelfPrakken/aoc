package com.aoc.aoc2026.util;

import java.util.Arrays;
import java.util.List;

/**
 * Rechthoekig raster van tekens, intern opgeslagen als een platte array:
 * cel (x, y) staat op index y * width + x. x is de kolom, y de rij, (0, 0) is
 * linksboven.
 */
public class Grid {
    private final char[] cells;
    private final int width;
    private final int height;

    public Grid(List<String> lines) {
        // lege regels aan het eind (bijv. een afsluitende newline) negeren
        int rowCount = lines.size();
        while (rowCount > 0 && lines.get(rowCount - 1).isEmpty()) {
            rowCount--;
        }
        if (rowCount == 0) {
            throw new IllegalArgumentException("Grid needs at least one non-empty line");
        }
        this.height = rowCount;
        this.width = lines.get(0).length();
        this.cells = new char[width * height];

        for (int y = 0; y < height; y++) {
            String line = lines.get(y);
            if (line.length() != width) {
                throw new IllegalArgumentException(
                        "Line " + y + " has length " + line.length() + ", expected " + width);
            }
            line.getChars(0, width, cells, y * width);
        }
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean inBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    // Teken op (x, y); controleert de grenzen niet.
    public char get(int x, int y) {
        return cells[y * width + x];
    }

    // Of (x, y) het gegeven teken bevat; controleert de grenzen niet.
    public boolean is(int x, int y, char expected) {
        return cells[y * width + x] == expected;
    }

    public void set(int x, int y, char value) {
        cells[y * width + x] = value;
    }

    // Kolommen in rij y die het gegeven teken bevatten, oplopend gesorteerd.
    public int[] columnsWith(int y, char expected) {
        int[] columns = new int[width];
        int found = 0;
        int rowStart = y * width;
        for (int x = 0; x < width; x++) {
            if (cells[rowStart + x] == expected) {
                columns[found++] = x;
            }
        }
        return Arrays.copyOf(columns, found);
    }

    // Aantal cellen in het hele raster met het gegeven teken.
    public long count(char expected) {
        long total = 0;
        for (char cell : cells) {
            if (cell == expected) {
                total++;
            }
        }
        return total;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder((width + 1) * height);
        for (int y = 0; y < height; y++) {
            sb.append(cells, y * width, width).append('\n');
        }
        return sb.toString();
    }
}
