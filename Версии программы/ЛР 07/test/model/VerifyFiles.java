package model;
import controller.*;
import java.awt.Color;
import java.nio.file.*;
public final class VerifyFiles {
    public static void main(String[] args) throws Exception {
        Path path=Files.createTempFile("drawing-test-",".draw");
        try { verify(path); } finally { Files.deleteIfExists(path); }
    }
    private static void verify(Path path) throws Exception {
        var c=new DrawingController();
        var files=new FileController(c, new model.DrawingFiles());
        Files.writeString(path,"old");
        if(files.canSave()) throw new AssertionError("empty");
        try { files.save(path); throw new AssertionError("empty save"); } catch (IllegalStateException expected) {}
        if(!Files.readString(path).equals("old")) throw new AssertionError("overwritten");
        c.addShape(new Line(3,4,12,15,Color.BLUE));
        c.addShape(new Rectangle(4,5,11,19,true,Color.RED));
        c.addShape(new Circle(5,6,16,19,false,Color.GREEN));
        c.addShape(new Text(25,40,18,"Привет",Color.BLACK));
        c.addShape(new PathShape(new VertexPath(java.util.List.of(new VertexPath.Vertex(5,5),
                new VertexPath.Vertex(9,12),new VertexPath.Vertex(17,2)),true),true,Color.BLUE));
        files.save(path);
        byte[] expected=Files.readAllBytes(path);
        Drawing before=c.getDrawing();
        files.open(path);
        if(before.nShapes()!=c.getDrawing().nShapes() || c.getUndoDescription()!=null) throw new AssertionError("load");
        if (files.canSave()) throw new AssertionError("freshly loaded document");
        try { files.save(path); throw new AssertionError("duplicate save"); } catch (IllegalStateException ok) {}
        new DrawingFiles().save(path, NonEmptyDrawing.of(c.getDrawing()));
        if(!java.util.Arrays.equals(expected,Files.readAllBytes(path))) throw new AssertionError("round trip");
        Drawing loaded=c.getDrawing();
        Files.write(path,java.util.Arrays.copyOf(expected,expected.length-1));
        try { files.open(path); throw new AssertionError("truncation"); } catch(java.io.IOException ok) {}
        if(c.getDrawing()!=loaded) throw new AssertionError("partial load");
        c.selectAll(); c.deleteSelectedShapes();
        if(files.canSave()) throw new AssertionError("deleted");
        c.undo(); if(files.canSave()) throw new AssertionError("undo");
        System.out.println("OK empty guard, codec round trip, truncated file, delete and undo");
    }
}