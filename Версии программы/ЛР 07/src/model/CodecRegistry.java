package model;
import java.util.*;
import java.io.*;
final class CodecRegistry {
    private record Entry<T extends Shape>(String tag, Class<T> type, ShapeCodec<T> codec) {
        void write(Shape shape, DataOutput out) throws IOException {
            out.writeUTF(tag);
            codec.write(type.cast(shape), out);
        }
    }
    private final Map<String,Entry<?>> readers = new HashMap<>();
    private final Map<Class<?>,Entry<?>> writers = new HashMap<>();
    CodecRegistry() {
        register("Line", Line.class, new LineCodec());
        register("Rectangle", Rectangle.class, new RectangleCodec());
        register("Circle", Circle.class, new CircleCodec());
        register("Text", Text.class, new TextCodec());
        register("PathShape", PathShape.class, new PathShapeCodec());
    }
    private <T extends Shape> void register(String tag, Class<T> type, ShapeCodec<T> codec) {
        var entry = new Entry<>(tag,type,codec);
        readers.put(tag,entry);
        writers.put(type,entry);
    }
    Shape read(DataInput in) throws IOException {
        var entry = readers.get(in.readUTF());
        if (entry == null) throw new IOException("Неизвестный тип фигуры");
        return entry.codec().read(in);
    }
    void write(Shape shape, DataOutput out) throws IOException {
        var entry = writers.get(shape.getClass());
        if (entry == null) throw new IOException("Нет кодека для фигуры");
        entry.write(shape,out);
    }
}