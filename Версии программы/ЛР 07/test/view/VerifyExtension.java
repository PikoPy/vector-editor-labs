package view;

import controller.DrawingController;
import java.awt.Color;
import java.awt.Point;
import javax.swing.*;
import model.Line;

public final class VerifyExtension {
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var editor = new DrawingController();
            Tool threeClicks = new Tool("Три щелчка", null, null, null) {
                Gesture gesture(DrawingController target, ToolBox tools, DrawingPanel panel) {
                    return new Gesture() {
                        int clicks;
                        public void press(Point p, boolean extend) {
                            if (++clicks == 3) target.addShape(new Line(0, 0, p.x, p.y, Color.BLUE));
                        }
                    };
                }
            };
            var catalog = new java.util.ArrayList<>(Tool.values());
            catalog.add(threeClicks);
            var tools = new ToolBox(editor, catalog);
            var panel = new DrawingPanel();
            var mouse = new MouseListener(editor, tools, panel);
            for (var c : tools.getComponents())
                if (c instanceof JToggleButton b && "Три щелчка".equals(b.getText())) b.doClick();
            for (int i=0; i<3; i++) {
                assert editor.getDrawing().nShapes() == 0;
                mouse.mousePressed(VerifyLab3.event(panel, 501, i+5, i+7, 1));
            }
            assert editor.getDrawing().nShapes() == 1;
            editor.undo();
            assert editor.getDrawing().nShapes() == 0;
        });
    }
}
