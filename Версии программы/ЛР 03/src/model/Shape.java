package model;

import java.awt.Color;
import java.awt.geom.Rectangle2D;
import java.util.concurrent.atomic.AtomicLong;

/** Base value for a committed figure or an independent preview. */
public abstract sealed class Shape permits Circle, Line, Rectangle, Text {
    private static final AtomicLong NEXT_ID = new AtomicLong();
    private final long id;
    private final int x1;
    private final int y1;
    private final int x2;
    private final int y2;
    private final int argb;

    Shape(int x1, int y1, int x2, int y2, Color color) {
        this(NEXT_ID.incrementAndGet(), x1, y1, x2, y2, color);
    }

    Shape(long id, int x1, int y1, int x2, int y2, Color color) {
        this.id = id;
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.argb = color.getRGB();
    }

    public final long id() { return id; }
    public final Color getColor() { return new Color(argb, true); }
    final int x1() { return x1; }
    final int y1() { return y1; }
    final int x2() { return x2; }
    final int y2() { return y2; }

    final Rectangle2D box() {
        return new Rectangle2D.Double(Math.min(x1, x2), Math.min(y1, y2),
                Math.abs((double) x2 - x1), Math.abs((double) y2 - y1));
    }

    public abstract java.awt.Shape outline();
    public abstract boolean filled();
    abstract String typeName();
    abstract Shape copy(int x1, int y1, int x2, int y2, Color color);

    boolean includes(int x, int y) {
        Rectangle2D b = outline().getBounds2D();
        return new Rectangle2D.Double(b.getX() - 2, b.getY() - 2,
                b.getWidth() + 4, b.getHeight() + 4).contains(x, y);
    }

    public final Shape moved(int dx, int dy) {
        return dx == 0 && dy == 0 ? this :
            copy(Math.addExact(x1, dx), Math.addExact(y1, dy),
                    Math.addExact(x2, dx), Math.addExact(y2, dy), getColor());
    }

    final Shape recolored(Color color) {
        return argb == color.getRGB() ? this : copy(x1, y1, x2, y2, color);
    }
}
