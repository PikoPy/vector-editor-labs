package model;
public final class NonEmptyDrawing {
    private final Drawing snapshot;
    private NonEmptyDrawing(Drawing snapshot) { this.snapshot = snapshot; }
    public static NonEmptyDrawing of(Drawing snapshot) {
        if (snapshot.nShapes()==0) throw new IllegalStateException("Сначала создайте фигуру");
        return new NonEmptyDrawing(snapshot);
    }
    Drawing snapshot() { return snapshot; }
}