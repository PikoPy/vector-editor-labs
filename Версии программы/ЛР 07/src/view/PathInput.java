package view;
import java.awt.Point;
import java.awt.Color;
import java.util.*;
import model.*;
import controller.DrawingController;
final class PathInput implements Gesture {
    private final boolean closedPath;
    private final List<VertexPath.Vertex> vertices = new ArrayList<>();
    private final DrawingPanel panel;
    private final DrawingController controller;
    private final ToolBox tools;
    PathInput(DrawingPanel panel, DrawingController controller, ToolBox tools, boolean closedPath) {
        this.closedPath = closedPath;
        this.panel=panel; this.controller=controller; this.tools=tools;
    }
    public void press(Point point, boolean extend) {
        if (vertices.size() >= 100_000) return;
        vertices.add(new VertexPath.Vertex(point.x,point.y));
        move(point);
    }
    public void move(Point cursor) {
        if (vertices.isEmpty()) return;
        var points=new ArrayList<>(vertices);
        // At the document limit the preview contains only confirmed vertices.
        if (points.size() < 100_000) points.add(new VertexPath.Vertex(cursor.x,cursor.y));
        boolean closed=closedPath && points.size()>=3;
        panel.preview(new PathShape(new VertexPath(points,closed),tools.getFill(),tools.getColor()),Set.of(),0,0);
    }
    public void finish() {
        boolean closed=closedPath;
        if (vertices.size()<(closed?3:2)) return;
        var shape=new PathShape(new VertexPath(vertices,closed),tools.getFill(),tools.getColor());
        cancel(); controller.addShape(shape);
    }
    public void cancel() { vertices.clear(); panel.preview(null,Set.of(),0,0); }
}