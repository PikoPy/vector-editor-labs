package model;

import controller.DrawingController;
import controller.FileController;
import java.awt.Color;
import java.nio.file.Files;

public final class VerifySavedVersion {
    public static void main(String[] args) throws Exception {
        var path = Files.createTempFile("revision", ".draw");
        try {
            var editor = new DrawingController();
            var files = new FileController(editor, new model.DrawingFiles());
            editor.addShape(new Rectangle(0, 0, 20, 20, false, Color.BLUE));
            editor.addShape(new Line(30, 30, 40, 40, Color.BLACK));
            files.save(path);
            Drawing saved = editor.getDrawing();
            assert !files.canSave();
            editor.selectAll();
            editor.fillSelection(true);
            var iter = editor.getDrawing().iterator();
            assert iter.next().filled() && !iter.next().filled();
            assert files.canSave();
            editor.undo();
            assert editor.getDrawing() == saved && !files.canSave();
            editor.redo();
            assert files.canSave();
            try {
                files.save(path.resolve("missing"));
                throw new AssertionError("write unexpectedly succeeded");
            } catch (java.io.IOException expected) {
                assert files.canSave();
            }
        } finally {
            Files.deleteIfExists(path);
        }
    }
}
