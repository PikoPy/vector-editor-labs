package model;
import java.awt.Color;
import java.awt.geom.Path2D;
import java.util.List;
public final class PathShape extends Shape {
    private final VertexPath path;
    private final boolean filled;
    public PathShape(VertexPath path, boolean fill, Color color) {
        super(0,0,0,0,color);
        this.path=path;
        filled=path.closed() && fill;
    }
    private PathShape(long id, VertexPath path, boolean fill, Color color) {
        super(id,0,0,0,0,color);
        this.path=path; filled=fill;
    }
    public boolean closed() { return path.closed(); }
    VertexPath path() { return path; }
    Shape withFill(boolean value) { return !path.closed() || value == filled ? this : new PathShape(id(), path, value, getColor()); }
    @Override public boolean filled() { return filled; }
    String typeName() { return path.closed()?"многоугольник":"ломаная"; }
    Shape translatedCopy(int dx, int dy, Color color) {
        var vertices=path.vertices().stream().map(p -> new VertexPath.Vertex(
                Math.addExact(p.x(),dx),Math.addExact(p.y(),dy))).toList();
        return new PathShape(id(),new VertexPath(vertices,path.closed()),filled,color);
    }
    public java.awt.Shape outline() {
        var result=new Path2D.Double();
        var vertices=path.vertices();
        result.moveTo(vertices.get(0).x(),vertices.get(0).y());
        for (int i=1;i<vertices.size();i++) result.lineTo(vertices.get(i).x(),vertices.get(i).y());
        if (path.closed()) result.closePath();
        return result;
    }
}