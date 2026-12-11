package view.render;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

import model.Shape;

public final class ShapeRenderer implements RenderSurface {
    private final java.util.List<view.Tool> catalog;
    public ShapeRenderer() { this(view.Tool.values()); }
    public ShapeRenderer(java.util.List<view.Tool> catalog) { this.catalog = java.util.List.copyOf(catalog); }

    public void render(Graphics2D graphics, Shape shape, boolean selected) {
        java.awt.Shape outline = shape.outline();
        graphics.setStroke(new BasicStroke(2.0f));
        view.Tool.forShape(shape, catalog).paint(graphics, shape);
        if (selected) {
            graphics.setColor(Color.MAGENTA);
            graphics.setStroke(new BasicStroke(1.0f));
            var bounds = outline.getBounds2D();
            graphics.draw(new java.awt.geom.Rectangle2D.Double(bounds.getX() - 4, bounds.getY() - 4,
                    bounds.getWidth() + 8, bounds.getHeight() + 8));
        }
    }
}
