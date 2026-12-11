package model;

import java.awt.Color;

public final class Line extends Shape {

    public Line(int x1, int y1, int x2, int y2, Color color) {
        super(x1, y1, x2, y2, color);
    }

    private Line(long id, int x1, int y1, int x2, int y2, Color color) {
        super(id, x1, y1, x2, y2, color);
    }

    @Override public boolean filled() { return false; }
    @Override String typeName() { return "линия"; }

    @Override public java.awt.Shape outline() {
        return new java.awt.geom.Line2D.Double(x1(), y1(), x2(), y2());
    }

    @Override Shape translatedCopy(int dx, int dy, Color color) {
        return new Line(id(), Math.addExact(x1(), dx), Math.addExact(y1(), dy), Math.addExact(x2(), dx), Math.addExact(y2(), dy), color);
    }
}
