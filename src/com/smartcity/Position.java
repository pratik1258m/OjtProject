package com.smartcity;

/**
 * Represents a (row, col) coordinate on the 10x10 city grid (0 to 9).
 */
public record Position(int row, int col) {

    public static final int MIN = 0;
    public static final int MAX = 9;

    public Position {
        if (row < MIN || row > MAX || col < MIN || col > MAX) {
            throw new IllegalArgumentException(
                    "Row and col must be between 0 and 9, got (" + row + ", " + col + ")");
        }
    }

    /** Returns Manhattan distance to another position. */
    public int distanceTo(Position other) {
        return Math.abs(row - other.row) + Math.abs(col - other.col);
    }

    /** Moves up to {@code steps} cells toward {@code target}. */
    public Position moveToward(Position target, int steps) {
        int r = row;
        int c = col;
        int remaining = steps;

        if (r != target.row && remaining > 0) {
            int move = Math.min(remaining, Math.abs(target.row - r));
            r += Integer.signum(target.row - r) * move;
            remaining -= move;
        }
        if (c != target.col && remaining > 0) {
            int move = Math.min(remaining, Math.abs(target.col - c));
            c += Integer.signum(target.col - c) * move;
        }
        return new Position(r, c);
    }

    @Override
    public String toString() {
        return "(" + row + "," + col + ")";
    }
}
