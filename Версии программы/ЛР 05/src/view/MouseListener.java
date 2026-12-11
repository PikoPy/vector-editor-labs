package view;

import controller.DrawingController;
import java.awt.event.*;
import java.util.Set;
import javax.swing.*;

/** Dispatches Swing input to the selected tool's gesture. */
final class MouseListener extends MouseAdapter {
    private final ToolBox tools;
    private final DrawingPanel panel;
    private final DrawingController controller;
    private Gesture active;

    MouseListener(DrawingController controller, ToolBox tools, DrawingPanel panel) {
        this.controller = controller;
        this.tools = tools;
        this.panel = panel;
        tools.onToolChanged(this::activate);
        activate();
        bind("ENTER", () -> active.finish());
        bind("ESCAPE", this::discardPreview);
    }

    private void activate() {
        discardPreview();
        active = tools.tool().gesture(controller, tools, panel);
    }

    void discardPreview() {
        if (active != null) active.cancel();
        panel.preview(null, Set.of(), 0, 0);
    }

    private void bind(String key, Runnable action) {
        panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), key);
        panel.getActionMap().put(key, new AbstractAction() {
            public void actionPerformed(ActionEvent event) { action.run(); }
        });
    }

    public void mousePressed(MouseEvent e) {
        if (SwingUtilities.isLeftMouseButton(e)) active.press(e.getPoint(), e.isShiftDown());
    }
    public void mouseReleased(MouseEvent e) {
        if (SwingUtilities.isLeftMouseButton(e)) active.release(e.getPoint());
    }
    public void mouseMoved(MouseEvent e) { active.move(e.getPoint()); }
    public void mouseDragged(MouseEvent e) { active.drag(e.getPoint()); }
}
