package model;
import java.awt.Color;
import java.io.*;
final class TextCodec implements ShapeCodec<Text> {
    public void write(Text s, DataOutput out) throws IOException {
        out.writeInt(s.x1()); out.writeInt(s.y1());
        out.writeInt(s.fontSize()); out.writeUTF(s.content());
        out.writeInt(s.getColor().getRGB());
    }
    public Text read(DataInput in) throws IOException {
        return new Text(in.readInt(), in.readInt(), in.readInt(), in.readUTF(), new Color(in.readInt(), true));
    }
}