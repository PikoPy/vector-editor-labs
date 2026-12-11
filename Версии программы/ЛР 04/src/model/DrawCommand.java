package model;

interface DrawCommand {
    Drawing apply(Drawing drawing);
    String description();
}
