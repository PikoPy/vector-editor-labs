package view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.util.Set;
import controller.DrawingController;
import model.Drawing;
import javax.swing.JOptionPane;
import javax.swing.ImageIcon;
import javax.swing.JToggleButton;
import model.Circle;
import model.Line;
import model.Rectangle;
import model.Shape;
import model.Text;

/** Swing tools describe their button, construction gesture and rendering. */
public class Tool {
    static final Tool SELECT = new Tool("Select and move shapes", "cursor", null, null) {
        Gesture gesture(DrawingController editor, ToolBox tools, DrawingPanel panel) {
            return new Drag(editor, panel) {
                Set<Long> targets;
                public void press(Point point, boolean extend) {
                    var hit = editor.selectAt(point, extend);
                    if (hit == null) { cancel(); return; }
                    tools.setColor(hit.getColor());
                    targets = editor.selectedIds();
                    begin(point);
                }
                void update(Point end, boolean commit) {
                    int dx = end.x - start.x, dy = end.y - start.y;
                    if (commit) editor.moveSelectedShapes(targets, dx, dy);
                    else panel.preview(null, targets, dx, dy);
                }
            };
        }
    };
    static final Tool LINE = new Tool("Draw lines", "line", Line.class, (a,b,f,c) -> new Line(a.x,a.y,b.x,b.y,c));
    static final Tool RECTANGLE = new Tool("Draw squares and rectangles", "rectangle", Rectangle.class,
        (a,b,f,c) -> new Rectangle(a.x,a.y,b.x,b.y,f,c));
    static final Tool CIRCLE = new Tool("Draw circles and ellipses", "circle", Circle.class,
        (a,b,f,c) -> new Circle(a.x,a.y,b.x,b.y,f,c));
    static final Tool TEXT = new Tool("Create text", "text", Text.class, null) {
        Gesture gesture(DrawingController editor, ToolBox tools, DrawingPanel panel) {
            return (point, extend) -> {
                String text = JOptionPane.showInputDialog(panel, "Text to be inserted:");
                if (text != null && !text.isEmpty())
                    editor.addShape(new Text(point.x, point.y, tools.getFontSize(), text, tools.getColor()));
            };
        }
    };
    static final Tool POLYGON = new Tool("Многоугольник", null, model.PathShape.class, null) {
        Gesture gesture(DrawingController editor, ToolBox tools, DrawingPanel panel) {
            return new PathInput(panel, editor, tools, true);
        }
        boolean matches(Shape shape) {
            return shape instanceof model.PathShape p && p.closed();
        }
    };
    static final Tool POLYLINE = new Tool("Ломаная", null, model.PathShape.class, null) {
        Gesture gesture(DrawingController editor, ToolBox tools, DrawingPanel panel) {
            return new PathInput(panel, editor, tools, false);
        }
        boolean matches(Shape shape) {
            return shape instanceof model.PathShape p && !p.closed();
        }
    };

    public static java.util.List<Tool> values() {
        return java.util.List.of(SELECT, LINE, RECTANGLE, CIRCLE, TEXT, POLYGON, POLYLINE);
    }

    private final String label;
    private final String icon;
    private final Class<? extends Shape> figure;
    final ShapeFactory.Builder builder;

    Tool(String label, String icon, Class<? extends Shape> figure, ShapeFactory.Builder builder) {
        this.label = label;
        this.icon = icon;
        this.figure = figure;
        this.builder = builder;
    }

    JToggleButton button() {
        var button = icon == null ? new JToggleButton(label) :
            new JToggleButton(new ImageIcon("img/" + icon + ".png"));
        button.setToolTipText(label);
        return button;
    }

    boolean matches(Shape shape) { return figure == shape.getClass(); }

    Gesture gesture(DrawingController editor, ToolBox tools, DrawingPanel panel) {
        return new Drag(editor, panel) {
            private boolean fill;
            private Color color;
            public void press(Point point, boolean extend) {
                begin(point);
                fill = tools.getFill();
                color = tools.getColor();
            }
            void update(Point end, boolean commit) {
                if (commit && start.equals(end)) end = new Point(end.x + 25, end.y + 25);
                Shape result = builder.create(start, end, fill, color);
                if (commit) editor.addShape(result);
                else panel.preview(result, Set.of(), 0, 0);
            }
        };
    }

    private abstract static class Drag implements Gesture {
        private final DrawingController editor;
        private final DrawingPanel panel;
        protected Point start;
        private Drawing before;
        Drag(DrawingController editor, DrawingPanel panel) { this.editor = editor; this.panel = panel; }
        void begin(Point point) { start = point; before = editor.getDrawing(); }
        abstract void update(Point point, boolean commit);
        public void drag(Point point) { if (before == editor.getDrawing()) update(point, false); }
        public void release(Point point) {
            if (before == editor.getDrawing()) update(point, true);
            cancel();
            panel.preview(null, Set.of(), 0, 0);
        }
        public void cancel() { before = null; }
    }

    public static Tool forShape(Shape shape, Iterable<Tool> catalog) {
        for (Tool tool : catalog) if (tool.matches(shape)) return tool;
        throw new IllegalArgumentException("Для фигуры не зарегистрирован инструмент");
    }

    public void paint(Graphics2D graphics, Shape shape) {
        graphics.setColor(shape.getColor());
        if (shape.filled()) graphics.fill(shape.outline());
        else graphics.draw(shape.outline());
    }
}
