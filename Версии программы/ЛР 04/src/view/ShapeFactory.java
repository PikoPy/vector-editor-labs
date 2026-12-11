package view;

import java.awt.Color;
import java.awt.Point;

import model.Circle;
import model.Line;
import model.Rectangle;
import model.Shape;


final class ShapeFactory {
    @FunctionalInterface interface Builder {
        Shape create(Point start, Point end, boolean filled, Color color);
    }
}
