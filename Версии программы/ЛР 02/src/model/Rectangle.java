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

    @Override public boolean filled() { return filled; }
    @Override String typeName() { return "прямоугольник"; }

    @Override public java.awt.Shape outline() {
        return box();
    }

    @Override Shape copy(int x1, int y1, int x2, int y2, Color color) {
        return new Rectangle(id(), x1, y1, x2, y2, filled, color);
    }
}
