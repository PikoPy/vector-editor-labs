package model;
import java.awt.Dimension;
import java.nio.file.*;
import java.io.*;
import java.util.*;
public final class DrawingFiles implements DrawingStore {
    private static final int MAGIC = 0x44525731;
    private static final int LIMIT = 100000;
    private final CodecRegistry codecs = new CodecRegistry();
    public void save(Path path, NonEmptyDrawing source) throws IOException {
        var drawing = source.snapshot();
        if (drawing.nShapes()>LIMIT) throw new IOException("Слишком много фигур");
        Path temp = Files.createTempFile(path.toAbsolutePath().getParent(), "drawing-", ".tmp");
        try {
            try (var out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(temp)))) {
                out.writeInt(MAGIC);
                out.writeInt(drawing.getSize().width);
                out.writeInt(drawing.getSize().height);
                out.writeInt(drawing.nShapes());
                for (Shape shape : drawing) codecs.write(shape,out);
            }
            Files.move(temp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(temp); }
    }
    public Drawing load(Path path) throws IOException {
        try (var in = new DataInputStream(new BufferedInputStream(Files.newInputStream(path)))) {
            if (in.readInt()!=MAGIC) throw new IOException("Неизвестный формат рисунка");
            Dimension size = new Dimension(in.readInt(),in.readInt());
            int count = in.readInt();
            if (count<1 || count>LIMIT) throw new IOException("Недопустимое число фигур");
            var shapes = new ArrayList<Shape>();
            for (int i=0;i<count;i++) shapes.add(codecs.read(in));
            if (in.read()!=-1) throw new IOException("Лишние данные в конце файла");
            return new Drawing(size.width,size.height,shapes);
        } catch (IllegalArgumentException ex) { throw new IOException("Некорректный рисунок",ex); }
    }
}