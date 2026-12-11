package model;

import java.util.ArrayDeque;
import java.util.Deque;

final class CommandManager {
    private record Revision(Drawing before, Drawing after, String description) {}

    private final Deque<Revision> past = new ArrayDeque<>();
    private final Deque<Revision> future = new ArrayDeque<>();
    private final ChangePublisher publisher=new ChangePublisher();
    Runnable subscribe(java.util.function.Consumer<DrawingDiff> listener) {
        return publisher.subscribe(listener);
    }
    private Drawing current;

    CommandManager(Drawing initial) { current = initial; }

    Drawing snapshot() { return current; }

    boolean execute(String description, java.util.function.UnaryOperator<Drawing> change) {
        Drawing next = change.apply(current);
        if (next == current) return false;
        past.push(new Revision(current, next, description));
        Drawing before=current;
        current = next;
        future.clear();
        publisher.publish(DrawingDiff.between(before,current));
        return true;
    }

    boolean undo() {
        if (past.isEmpty()) return false;
        Revision revision = past.pop();
        current = revision.before();
        future.push(revision);
        publisher.publish(DrawingDiff.between(revision.after(),current));
        return true;
    }

    boolean redo() {
        if (future.isEmpty()) return false;
        Revision revision = future.pop();
        current = revision.after();
        past.push(revision);
        publisher.publish(DrawingDiff.between(revision.before(),current));
        return true;
    }

    String undoDescription() { return past.isEmpty() ? null : past.peek().description(); }
    String redoDescription() { return future.isEmpty() ? null : future.peek().description(); }
}
