package model;

import java.awt.Dimension;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.UnaryOperator;

/** Immutable snapshot in back-to-front drawing order. */
public final class Drawing implements Iterable<Shape> {
    private final int width;
    private final int height;
    private final List<Shape> shapes;

    Drawing(Dimension size) {
        this(size.width, size.height, List.of());
    }

    private Drawing(int width, int height, List<Shape> shapes) {
        if (width <= 0 || height <= 0) throw new IllegalArgumentException("Invalid canvas size");
        this.width = width;
        this.height = height;
        this.shapes = List.copyOf(shapes);
    }

    public Dimension getSize() { return new Dimension(width, height); }

    public Shape getShapeAt(Point p) {
        for (int i = shapes.size() - 1; i >= 0; i--) {
            Shape shape = shapes.get(i);
            if (shape.includes(p.x, p.y)) return shape;
        }
        return null;
    }

    Drawing add(Shape shape) {
        if (shapes.stream().anyMatch(existing -> existing.id() == shape.id())) return this;
        List<Shape> next = new ArrayList<>(shapes);
        next.add(shape);
        return new Drawing(width, height, next);
    }

    Drawing remove(Set<Long> ids) {
        List<Shape> next = shapes.stream().filter(s -> !ids.contains(s.id())).toList();
        return next.size() == shapes.size() ? this : new Drawing(width, height, next);
    }

    Drawing transform(Set<Long> ids, UnaryOperator<Shape> operation) {
        List<Shape> next = shapes.stream().map(s -> ids.contains(s.id()) ? operation.apply(s) : s).toList();
        return next.equals(shapes) ? this : new Drawing(width, height, next);
    }

    public int nShapes() { return shapes.size(); }
    @Override public Iterator<Shape> iterator() { return shapes.iterator(); }
}
