package view;
import javax.swing.*;
import controller.*;
import java.io.*;
final class FileActions implements FileController.Dialog {
    private final JFileChooser chooser = new JFileChooser();
    private final FileController files;
    private final JMenu menu;
    FileActions(JMenu menu, DrawingController editor) {
        this.menu = menu;
        files = new FileController(editor, new model.DrawingFiles());
        var open = new JMenuItem("Открыть…");
        var save = new JMenuItem("Сохранить…");
        menu.insert(open,1); menu.insert(save,2);
        open.addActionListener(e -> choose(false));
        save.addActionListener(e -> choose(true));
        save.setEnabled(files.canSave());
        editor.addListener(() -> save.setEnabled(files.canSave()));
    }
    private void choose(boolean save) {
        int result = save ? chooser.showSaveDialog(menu) : chooser.showOpenDialog(menu);
        if (result != JFileChooser.APPROVE_OPTION) return;
        var path = chooser.getSelectedFile().toPath();
        if (save) files.requestSave(path, this);
        else files.requestOpen(path, this);
    }

    public boolean confirmOverwrite(java.nio.file.Path path) {
        return JOptionPane.showConfirmDialog(menu, "Заменить файл " + path.getFileName() + "?",
                "Сохранение", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(menu, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}
