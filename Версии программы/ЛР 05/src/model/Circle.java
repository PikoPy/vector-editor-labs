package model;

import java.awt.Color;

public final class Circle extends Shape {
    private final boolean filled;

    public Circle(int x1, int y1, int x2, int y2, boolean filled, Color color) {
        super(x1, y1, x2, y2, color);
        this.filled = filled;
    }

    private Circle(long id, int x1, int y1, int x2, int y2, boolean filled, Color color) {
        super(id, x1, y1, x2, y2, color);
        this.filled = filled;
    }

    @Override Shape withFill(boolean value) { return value == filled ? this : new Circle(id(), x1(), y1(), x2(), y2(), value, getColor()); }
    @Override public boolean filled() { return filled; }
    @Override String typeName() { return "эллипс"; }

    @Override public java.awt.Shape outline() {
        var b = box();
        return new java.awt.geom.Ellipse2D.Double(b.getX(), b.getY(), b.getWidth(), b.getHeight());
    }

    @Override Shape translatedCopy(int dx, int dy, Color color) {
        return new Circle(id(), Math.addExact(x1(), dx), Math.addExact(y1(), dy), Math.addExact(x2(), dx), Math.addExact(y2(), dy), filled, color);
    }
}
