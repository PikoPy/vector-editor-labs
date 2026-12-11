package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import model.Drawing;
import model.Shape;
import view.render.ShapeRenderer;

final class DrawingPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final view.render.RenderSurface renderer;
    DrawingPanel(view.render.RenderSurface renderer) { this.renderer = renderer; initialize(); }
    private Drawing drawing;
    private Set<Long> selection = Set.of();
    private Set<Long> moving = Set.of();
    private Shape draft;
    private int dx;
    private int dy;

    DrawingPanel() { this(new ShapeRenderer()); }
    private void initialize() {
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(Color.BLACK));
    }

    void showDrawing(Drawing snapshot, Set<Long> selectedIds) {
        drawing = snapshot;
        selection = selectedIds;
        revalidate();
        repaint();
    }

    void preview(Shape shape, Set<Long> movingIds, int offsetX, int offsetY) {
        draft = shape;
        moving = movingIds;
        dx = offsetX;
        dy = offsetY;
        repaint();
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (drawing != null) {
                for (Shape shape : drawing) {
                    Shape shown = moving.contains(shape.id()) ? shape.moved(dx, dy) : shape;
                    renderer.render(g, shown, selection.contains(shape.id()));
                }
            }
            if (draft != null) renderer.render(g, draft, false);
        } finally {
            g.dispose();
        }
    }

    @Override public Dimension getPreferredSize() {
        return drawing == null ? super.getPreferredSize() : drawing.getSize();
    }
}
