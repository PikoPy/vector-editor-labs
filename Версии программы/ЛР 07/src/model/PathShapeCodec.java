package model;
import java.io.*;
import java.awt.Color;
import java.util.*;
final class PathShapeCodec implements ShapeCodec<PathShape> {
    public void write(PathShape shape,DataOutput out) throws IOException {
        var path=shape.path();
        out.writeBoolean(path.closed()); out.writeBoolean(shape.filled());
        out.writeInt(shape.getColor().getRGB()); out.writeInt(path.vertices().size());
        for (var p:path.vertices()) { out.writeInt(p.x()); out.writeInt(p.y()); }
    }
    public PathShape read(DataInput in) throws IOException {
        boolean closed=in.readBoolean(), fill=in.readBoolean();
        var color=new Color(in.readInt(),true);
        int count=in.readInt();
        if (count<(closed?3:2) || count>100000) throw new IOException("Некорректный контур");
        var points=new ArrayList<VertexPath.Vertex>();
        for(int i=0;i<count;i++) points.add(new VertexPath.Vertex(in.readInt(),in.readInt()));
        return new PathShape(new VertexPath(points,closed),fill,color);
    }
}