package model;

import java.util.Set;

record MoveCommand(Set<Long> ids, int dx, int dy) implements DrawCommand {
    MoveCommand { ids = Set.copyOf(ids); }
    @Override public Drawing apply(Drawing drawing) { return drawing.transform(ids, s -> s.moved(dx, dy)); }
    @Override public String description() { return "перемещение (" + ids.size() + ")"; }
}
