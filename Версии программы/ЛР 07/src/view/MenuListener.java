package view;

import view.MainMenu.NewDrawingDialog;

import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JOptionPane;

import controller.DrawingController;

public class MenuListener implements ActionListener {

    private final DrawingController controller;

    public MenuListener(DrawingController c) { this.controller = c; }

    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        if (cmd.equals("Quit")) System.exit(0);
        else if (cmd.equals("Undo")) controller.undo();
        else if (cmd.equals("Redo")) controller.redo();
        else if (cmd.equals("Select all")) controller.selectAll();
        else if (cmd.equals("Clear selection")) controller.clearSelection();
        else if (cmd.equals("Delete")) controller.deleteSelectedShapes();
        else if (cmd.equals("New")) {
            NewDrawingDialog diag = new NewDrawingDialog();
            Dimension size = diag.getNewSize();
            if (size != null) controller.newDrawing(size);
        }
        else JOptionPane.showMessageDialog(null, "Not implemented.",
                "Not implemented", JOptionPane.ERROR_MESSAGE);
    }
}
