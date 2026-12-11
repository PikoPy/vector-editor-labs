package model;

import java.awt.Color;
import java.util.Set;

record ColorCommand(Set<Long> ids, int argb) implements DrawCommand {
    ColorCommand { ids = Set.copyOf(ids); }
    ColorCommand(Set<Long> ids, Color color) { this(ids, color.getRGB()); }
    @Override public Drawing apply(Drawing drawing) {
        Color color = new Color(argb, true);
        return drawing.transform(ids, s -> s.recolored(color));
    }
    @Override public String description() { return "цвет (" + ids.size() + ")"; }
}
