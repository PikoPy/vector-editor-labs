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

    public Document(Drawing initial) { history = new CommandManager(Objects.requireNonNull(initial)); }
    public Drawing snapshot() { return history.snapshot(); }
    public boolean add(Shape shape) { return history.execute(new AddCommand(Objects.requireNonNull(shape))); }
    public boolean delete(Set<Long> ids) { return history.execute(new DeleteCommand(ids)); }
    public boolean move(Set<Long> ids, int dx, int dy) { return history.execute(new MoveCommand(ids, dx, dy)); }
    public boolean recolor(Set<Long> ids, Color color) { return history.execute(new ColorCommand(ids, color)); }
    public boolean fill(Set<Long> ids, boolean value) {
        var targets = Set.copyOf(ids);
        return history.execute(new DrawCommand() {
            public Drawing apply(Drawing drawing) { return drawing.transform(targets, s -> s.withFill(value)); }
            public String description() { return "заливка"; }
        });
    }
    public boolean undo() { return history.undo(); }
    public boolean redo() { return history.redo(); }
    public String undoDescription() { return history.undoDescription(); }
    public String redoDescription() { return history.redoDescription(); }
}
