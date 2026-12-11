package model;

import controller.*;
import java.awt.Color;
import java.nio.file.*;

public final class VerifyDialog {
    static final class Answer implements FileController.Dialog {
        boolean allow, asked, failed;
        public boolean confirmOverwrite(Path p) { asked = true; return allow; }
        public void showError(String message) { failed = true; }
    }

    public static void main(String[] args) throws Exception {
        Path path = Files.createTempFile("decision", ".draw");
        try {
            var editor = new DrawingController();
            var files = new FileController(editor, new DrawingFiles());
            var answer = new Answer();
            editor.addShape(new Line(0, 0, 10, 10, Color.BLACK));
            files.requestSave(path, answer);
            assert answer.asked && files.canSave() && Files.size(path) == 0;
            answer.allow = true;
            files.requestSave(path, answer);
            assert !files.canSave() && Files.size(path) > 0;
            Drawing saved = editor.getDrawing();
            files.requestOpen(path.resolve("missing"), answer);
            assert answer.failed && editor.getDrawing() == saved;
        } finally { Files.deleteIfExists(path); }
    }
}
