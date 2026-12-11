package controller;
import model.*;
import java.io.IOException;
import java.nio.file.Path;
public final class FileController {
    public interface Dialog {
        boolean confirmOverwrite(Path path);
        void showError(String message);
    }

    public void requestSave(Path path, Dialog dialog) {
        if (!canSave()) return;
        try {
            if (java.nio.file.Files.exists(path) && !dialog.confirmOverwrite(path)) return;
            save(path);
        } catch (IOException ex) {
            dialog.showError(ex.getMessage());
        }
    }

    public void requestOpen(Path path, Dialog dialog) {
        try {
            open(path);
        } catch (IOException ex) {
            dialog.showError(ex.getMessage());
        }
    }

    private Drawing saved;
    private final DrawingController editor;
    private final DrawingStore files;
    public FileController(DrawingController editor, DrawingStore files) {
        this.editor = java.util.Objects.requireNonNull(editor);
        this.files = java.util.Objects.requireNonNull(files);
    }
    public boolean canSave() { return editor.getDrawing().nShapes() > 0 && editor.getDrawing() != saved; }
    public void save(Path path) throws IOException { if (!canSave()) throw new IllegalStateException("Нет изменений для сохранения");
        Drawing snapshot = editor.getDrawing();
        files.save(path, NonEmptyDrawing.of(snapshot));
        saved = snapshot;
        editor.notifyChanged(); }
    public void open(Path path) throws IOException { Drawing loaded = files.load(path); saved = loaded; editor.opened(loaded); }
}