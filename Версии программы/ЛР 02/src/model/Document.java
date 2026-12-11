package model;

import java.awt.Color;
import java.awt.Dimension;
import java.util.Objects;
import java.util.Set;

/** Owns the sole write path for one document. */
public final class Document implements DrawingQuery {
    public Runnable subscribe(java.util.function.Consumer<DrawingDiff> listener) {
        return history.subscribe(listener);
    }
    private final CommandManager history;

    public Document(Dimension size) {
        history = new CommandManager(new Drawing(size));
    }

    public Drawing snapshot() { return history.snapshot(); }
    public boolean add(Shape shape) { return history.execute("добавление", s -> s.add(Objects.requireNonNull(shape))); }
    public boolean delete(Set<Long> ids) { return history.execute("удаление", s -> s.remove(ids)); }
    public boolean move(Set<Long> ids, int dx, int dy) { return history.execute("перемещение", s -> s.transform(ids, p -> p.moved(dx,dy))); }
    public boolean recolor(Set<Long> ids, Color color) { return history.execute("цвет", s -> s.transform(ids, p -> p.recolored(color))); }
    public boolean undo() { return history.undo(); }
    public boolean redo() { return history.redo(); }
    public String undoDescription() { return history.undoDescription(); }
    public String redoDescription() { return history.redoDescription(); }
}
