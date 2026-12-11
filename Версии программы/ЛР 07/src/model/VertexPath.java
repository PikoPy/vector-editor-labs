package model;
import java.util.List;
public record VertexPath(List<Vertex> vertices, boolean closed) {
    public record Vertex(int x, int y) {}
    public VertexPath {
        vertices = List.copyOf(vertices);
        if (vertices.size()<(closed?3:2) || vertices.size()>100000)
            throw new IllegalArgumentException("Недопустимое число вершин");
    }
}