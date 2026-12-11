package model;
import java.awt.Color;
import java.io.*;
final class RectangleCodec implements ShapeCodec<Rectangle> {
    public void write(Rectangle s, DataOutput out) throws IOException {
        out.writeInt(s.x1()); out.writeInt(s.y1());
        out.writeInt(s.x2()); out.writeInt(s.y2());
        out.writeBoolean(s.filled());
        out.writeInt(s.getColor().getRGB());
    }
    public Rectangle read(DataInput in) throws IOException {
        return new Rectangle(in.readInt(), in.readInt(), in.readInt(), in.readInt(), in.readBoolean(), new Color(in.readInt(), true));
    }
}