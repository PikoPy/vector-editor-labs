package view.render;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

import model.Shape;

public final class ShapeRenderer {
    public void render(Graphics2D graphics, Shape shape, boolean selected) {
        java.awt.Shape outline = shape.outline();
        graphics.setColor(shape.getColor());
        graphics.setStroke(new BasicStroke(2.0f));
        if (shape.filled()) graphics.fill(outline);
        else graphics.draw(outline);
        if (selected) {
            graphics.setColor(Color.MAGENTA);
            graphics.setStroke(new BasicStroke(1.0f));
            var bounds = outline.getBounds2D();
            graphics.draw(new java.awt.geom.Rectangle2D.Double(bounds.getX() - 4, bounds.getY() - 4,
                    bounds.getWidth() + 8, bounds.getHeight() + 8));
        }
    }
}
