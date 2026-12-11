package view;

import java.awt.Color;
import java.awt.Point;
import java.awt.event.InputEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Set;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import controller.DrawingController;
import model.Drawing;
import model.Shape;
import model.Text;
import model.Tool;

/** Drafts and offsets belong to the gesture, outside the document. */
final class MouseListener extends MouseAdapter {
    private record Gesture(Drawing before, Point start, Tool tool, Color color,
                           boolean filled, Set<Long> moving) {}

    private final DrawingController controller;
    private final ToolBox tools;
    private final DrawingPanel panel;
    private final ShapeFactory factory = new ShapeFactory();
    private Gesture gesture;

    MouseListener(DrawingController controller, ToolBox tools, DrawingPanel panel) {
        this.controller = controller;
        this.tools = tools;
        this.panel = panel;
    }

    void discardPreview() {
        gesture = null;
        panel.preview(null, Set.of(), 0, 0);
    }

    @Override public void mousePressed(MouseEvent event) {
        if (!SwingUtilities.isLeftMouseButton(event)) return;
        discardPreview();
        Point point = event.getPoint();
        Tool tool = tools.tool();
        if (tool == Tool.TEXT) {
            String text = JOptionPane.showInputDialog(panel, "Text to be inserted:");
            if (text != null && !text.isEmpty()) {
                controller.addShape(new Text(point.x, point.y, tools.getFontSize(), text, tools.getColor()));
            }
            return;
        }
        if (tool == Tool.SELECT) {
            boolean extend = (event.getModifiersEx() & InputEvent.SHIFT_DOWN_MASK) != 0;
            Shape hit = controller.selectAt(point, extend);
            if (hit == null) return;
            tools.setColor(hit.getColor());
            if (hit instanceof Text text) tools.setFontSize(text.fontSize());
        }
        gesture = new Gesture(controller.getDrawing(), point, tool, tools.getColor(), tools.getFill(),
                tool == Tool.SELECT ? controller.selectedIds() : Set.of());
    }

    @Override public void mouseDragged(MouseEvent event) {
        if (gesture == null) return;
        Point point = event.getPoint();
        if (gesture.tool() == Tool.SELECT) {
            panel.preview(null, gesture.moving(), point.x - gesture.start().x, point.y - gesture.start().y);
        } else {
            panel.preview(shape(gesture, point), Set.of(), 0, 0);
        }
    }

    @Override public void mouseReleased(MouseEvent event) {
        if (!SwingUtilities.isLeftMouseButton(event) || gesture == null) return;
        Gesture completed = gesture;
        discardPreview();
        if (completed.before() != controller.getDrawing()) return;
        Point point = event.getPoint();
        if (completed.tool() == Tool.SELECT) {
            controller.moveSelectedShapes(completed.moving(), point.x - completed.start().x,
                    point.y - completed.start().y);
        } else {
            Point end = point.equals(completed.start())
                    ? new Point(point.x + 25, point.y + 25) : point;
            controller.addShape(shape(completed, end));
        }
    }

    private Shape shape(Gesture active, Point end) {
        return factory.create(active.tool(), active.start(), end, active.filled(), active.color());
    }
}
