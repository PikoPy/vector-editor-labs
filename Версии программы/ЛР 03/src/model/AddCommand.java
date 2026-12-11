package model;

record AddCommand(Shape shape) implements DrawCommand {
    @Override public Drawing apply(Drawing drawing) { return drawing.add(shape); }
    @Override public String description() { return "добавление: " + shape.typeName(); }
}
