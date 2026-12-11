package view;

import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;

public class MainMenu extends JMenuBar {

    public static class NewDrawingDialog extends JDialog implements ActionListener {
        private static final long serialVersionUID = 0;
        private JSpinner widthSpinner;
        private JSpinner heightSpinner;
        private JButton ok;
        private JButton cancel;
        private Dimension d;

        public NewDrawingDialog() {
            d = null;
            setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));
            setTitle("Drawing size");

            JPanel jp = new JPanel();
            jp.add(new JLabel("Width"));
            widthSpinner = new JSpinner(new SpinnerNumberModel(600, 10, 4096, 1));
            jp.add(widthSpinner);
            getContentPane().add(jp);

            jp = new JPanel();
            jp.add(new JLabel("Height"));
            heightSpinner = new JSpinner(new SpinnerNumberModel(450, 10, 4096, 1));
            jp.add(heightSpinner);
            getContentPane().add(jp);

            jp = new JPanel();
            ok = new JButton("OK");
            cancel = new JButton("Cancel");
            jp.add(ok);
            jp.add(cancel);
            getContentPane().add(jp);

            ok.addActionListener(this);
            cancel.addActionListener(this);

            setModal(true);
            pack();
            setVisible(true);
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (e.getSource().equals(ok)) {
                d = new Dimension((Integer) widthSpinner.getValue(),
                                  (Integer) heightSpinner.getValue());
            }
            setVisible(false);
        }

        public Dimension getNewSize() { return d; }
    }

    private static final long serialVersionUID = 0;
    private final JMenuItem clear, delete;
    private final JMenuItem undo;
    private final JMenuItem redo;

    public MainMenu(MenuListener listener) {
        JMenu fileMenu = new JMenu("File");
        JMenuItem newdrawing = new JMenuItem("New", icon("document-new.png"));
        JMenuItem quit = new JMenuItem("Quit", icon("system-log-out.png"));

        JMenu editMenu = new JMenu("Edit");
        undo = new JMenuItem("Undo", icon("edit-undo.png"));
        redo = new JMenuItem("Redo", icon("edit-redo.png"));

        JMenu selectionMenu = new JMenu("Selection");
        JMenuItem all = new JMenuItem("Select all", icon("edit-select-all.png"));
        clear = new JMenuItem("Clear selection", icon("edit-clear.png"));
        delete = new JMenuItem("Delete", icon("edit-delete.png"));

        JMenu helpMenu = new JMenu("Help");
        JMenuItem about = new JMenuItem("About", icon("dialog-information.png"));

        quit.setActionCommand("Quit");
        undo.setActionCommand("Undo");
        redo.setActionCommand("Redo");
        all.setActionCommand("Select all");
        clear.setActionCommand("Clear selection");
        delete.setActionCommand("Delete");
        newdrawing.setActionCommand("New");
        about.setActionCommand("About");

        redo.setAccelerator(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_Y, java.awt.Event.CTRL_MASK));
        newdrawing.setAccelerator(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_N, java.awt.Event.CTRL_MASK));
        undo.setAccelerator(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_Z, java.awt.Event.CTRL_MASK));
        quit.setAccelerator(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_Q, java.awt.Event.CTRL_MASK));
        clear.setAccelerator(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_C, java.awt.Event.CTRL_MASK));
        all.setAccelerator(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_A, java.awt.Event.CTRL_MASK));
        delete.setAccelerator(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_DELETE, 0));

        quit.addActionListener(listener);
        all.addActionListener(listener);
        undo.addActionListener(listener);
        redo.addActionListener(listener);
        about.addActionListener(listener);
        delete.addActionListener(listener);
        clear.addActionListener(listener);
        newdrawing.addActionListener(listener);

        fileMenu.add(newdrawing);
        fileMenu.addSeparator();
        fileMenu.add(quit);

        editMenu.add(undo);
        editMenu.add(redo);

        selectionMenu.add(all);
        selectionMenu.add(clear);
        selectionMenu.add(delete);

        helpMenu.add(about);

        add(fileMenu);
        add(editMenu);
        add(selectionMenu);
        add(helpMenu);
    }

    /** Обновляет пункты Undo/Redo по состоянию истории команд. */
    void updateSelection(boolean available) { clear.setEnabled(available); delete.setEnabled(available); }

    public void updateHistory(boolean canUndo, String undoDesc, boolean canRedo, String redoDesc) {
        undo.setEnabled(canUndo);
        undo.setText(canUndo ? "Undo: " + undoDesc : "Undo");
        redo.setEnabled(canRedo);
        redo.setText(canRedo ? "Redo: " + redoDesc : "Redo");
    }

    private static ImageIcon icon(String name) {
        java.net.URL url = MainMenu.class.getClassLoader().getResource("img/" + name);
        if (url != null) return new ImageIcon(url);
        java.io.File f = new java.io.File("img", name);
        return f.exists() ? new ImageIcon(f.getPath()) : null;
    }
}