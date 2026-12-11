package view;

import java.awt.Color;
import java.awt.Point;

import model.Circle;
import model.Line;
import model.Rectangle;
import model.Shape;
import model.Tool;

final class ShapeFactory {
    Shape create(Tool tool, Point start, Point end, boolean filled, Color color) {
        return switch (tool) {
            case RECTANGLE -> new Rectangle(start.x, start.y, end.x, end.y, filled, color);
            case CIRCLE -> new Circle(start.x, start.y, end.x, end.y, filled, color);
            case LINE -> new Line(start.x, start.y, end.x, end.y, color);
            default -> throw new IllegalArgumentException("Not a geometry tool: " + tool);
        };
    }
}
