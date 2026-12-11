package model;

import java.awt.Color;

public final class Rectangle extends Shape {
    private final boolean filled;

    public Rectangle(int x1, int y1, int x2, int y2, boolean filled, Color color) {
        super(x1, y1, x2, y2, color);
        this.filled = filled;
    }

    private Rectangle(long id, int x1, int y1, int x2, int y2, boolean filled, Color color) {
        super(id, x1, y1, x2, y2, color);
        this.filled = filled;
    }

    @Override Shape withFill(boolean value) { return value == filled ? this : new Rectangle(id(), x1(), y1(), x2(), y2(), value, getColor()); }
    @Override public boolean filled() { return filled; }
    @Override String typeName() { return "прямоугольник"; }

    @Override public java.awt.Shape outline() {
        return box();
    }

    @Override Shape translatedCopy(int dx, int dy, Color color) {
        return new Rectangle(id(), Math.addExact(x1(), dx), Math.addExact(y1(), dy), Math.addExact(x2(), dx), Math.addExact(y2(), dy), filled, color);
    }
}
