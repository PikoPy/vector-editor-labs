package model;
import java.awt.Color;
import java.io.*;
final class LineCodec implements ShapeCodec<Line> {
    public void write(Line s, DataOutput out) throws IOException {
        out.writeInt(s.x1()); out.writeInt(s.y1());
        out.writeInt(s.x2()); out.writeInt(s.y2());
        out.writeInt(s.getColor().getRGB());
    }
    public Line read(DataInput in) throws IOException {
        return new Line(in.readInt(), in.readInt(), in.readInt(), in.readInt(), new Color(in.readInt(), true));
    }
}