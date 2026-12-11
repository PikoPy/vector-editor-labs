package model;

import java.util.Set;

record DeleteCommand(Set<Long> ids) implements DrawCommand {
    DeleteCommand { ids = Set.copyOf(ids); }
    @Override public Drawing apply(Drawing drawing) { return drawing.remove(ids); }
    @Override public String description() { return "удаление (" + ids.size() + ")"; }
}
