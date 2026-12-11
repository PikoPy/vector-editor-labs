package controller;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import model.Document;
import model.Drawing;
import model.Shape;

public final class DrawingController {
    private final Set<Long> selection = new LinkedHashSet<>();
    private final List<DrawingListener> listeners = new ArrayList<>();
    private Document document = new Document(new Dimension(500, 380));

    public DrawingController() { observe(document); }
    private void observe(Document next) {
        Drawing previous = document.snapshot();
        document=next;
        document.subscribe(diff -> {
            for (var listener : List.copyOf(observers)) listener.accept(diff);
            selection.retainAll(diff.order());
            notifyChanged();
        });
        if (previous != next.snapshot()) {
            var diff = model.DrawingDiff.between(previous,next.snapshot());
            for (var listener : List.copyOf(observers)) listener.accept(diff);
        }
    }
    private final java.util.List<java.util.function.Consumer<model.DrawingDiff>> observers=new ArrayList<>();
    private final model.DrawingQuery readOnly = new model.DrawingQuery() {
        public Drawing snapshot() { return document.snapshot(); }
        public Runnable subscribe(java.util.function.Consumer<model.DrawingDiff> listener) {
            observers.add(java.util.Objects.requireNonNull(listener));
            return () -> observers.remove(listener);
        }
    };
    public model.DrawingQuery query() { return readOnly; }
    public void addListener(DrawingListener listener) { listeners.add(listener); }

    void notifyChanged() {
        for (DrawingListener listener : List.copyOf(listeners)) listener.drawingChanged();
    }

    public Drawing getDrawing() { return document.snapshot(); }
    public Set<Long> selectedIds() { return Set.copyOf(selection); }

    public Shape selectAt(Point point, boolean extend) {
        Shape hit = getDrawing().getShapeAt(point);
        if (!extend && (hit == null || !selection.contains(hit.id()))) selection.clear();
        if (hit != null) selection.add(hit.id());
        notifyChanged();
        return hit;
    }

    public void selectAll() {
        for (Shape shape : getDrawing()) selection.add(shape.id());
        notifyChanged();
    }

    public void clearSelection() {
        selection.clear();
        notifyChanged();
    }

    public void addShape(Shape shape) {
        document.add(shape);
    }

    public boolean hasSelection() { return !selection.isEmpty(); }

    public void deleteSelectedShapes() {
        document.delete(selection);
    }

    public void fillSelection(boolean value) { document.fill(selection, value); }

    public void colorSelectedShapes(Color color) {
        document.recolor(selection, color);
    }

    public void moveSelectedShapes(Set<Long> ids, int dx, int dy) {
        document.move(ids, dx, dy);
    }

    public void undo() {
        if (document.undo()) clearSelection();
    }

    public void redo() {
        if (document.redo()) clearSelection();
    }

    public String getUndoDescription() { return document.undoDescription(); }
    public String getRedoDescription() { return document.redoDescription(); }

    void opened(Drawing drawing) {
        observe(new Document(drawing));
        clearSelection();
    }
    public void newDrawing(Dimension size) {
        observe(new Document(size));
        clearSelection();
    }
}
