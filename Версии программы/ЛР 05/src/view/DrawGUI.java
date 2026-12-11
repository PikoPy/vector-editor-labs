package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.Toolkit;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuBar;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import model.Drawing;
import controller.DrawingController;

public class DrawGUI extends JFrame implements controller.DrawingListener {

        private class DrawingContainer extends JPanel {

                private static final long serialVersionUID = 0;

                private final DrawingPanel panel;

                private DrawingContainer(java.util.List<Tool> catalog) {
                        super(new GridBagLayout());
                        panel = new DrawingPanel(new view.render.ShapeRenderer(catalog));
                        this.add(panel);
                }

                private void setDrawing(Drawing d) {
                        panel.showDrawing(d, controller.selectedIds());
                        setPreferredSize(d.getSize());
                }

                private DrawingPanel getPanel() {
                        return panel;
                }
        }

        public class StatusBar extends JLabel {
                private static final long serialVersionUID = 0;

                public StatusBar() {
                        super();
                        super.setPreferredSize(new Dimension(100, 16));
                        setMessage("Ready");
                }

                public void setMessage(String message) {
                        setText(" " + message);
                }
        }

        private final DrawingController controller;
        private final DrawingContainer drawingContainer;
        
        private final MouseListener mouse;
        private final ToolBox tools;
        private final JScrollPane scrollpane;
        private final MainMenu mainMenu;

        private static final long serialVersionUID = 0;

        /* entry point in Main.java */

            public static void main(String[] args) { javax.swing.SwingUtilities.invokeLater(DrawGUI::new); }

    public DrawGUI() { this(Tool.values()); }

    DrawGUI(java.util.List<Tool> catalog) {
                this.setTitle("Draw 0.2");
                setIconImage(Toolkit.getDefaultToolkit().getImage("img/logo.png"));
                setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

                drawingContainer = new DrawingContainer(catalog);
                scrollpane = new JScrollPane(drawingContainer);

                controller = new DrawingController();
                controller.addListener(this);
                tools = new ToolBox(controller, catalog);
                mouse = new MouseListener(controller, tools, drawingContainer.getPanel());
                drawingContainer.getPanel().addMouseListener(mouse);
                drawingContainer.getPanel().addMouseMotionListener(mouse);

                getContentPane().add(tools, BorderLayout.WEST);
                getContentPane().add(scrollpane, BorderLayout.CENTER);

                MenuListener mainMenuListener = new MenuListener(controller);
                mainMenu = new MainMenu(mainMenuListener);
                new FileActions(mainMenu.getMenu(0), controller);
                this.setJMenuBar(mainMenu);

                drawingChanged();

                pack();
                setVisible(true);
        }

        @Override
        public void drawingChanged() {
                mouse.discardPreview();
                drawingContainer.setDrawing(controller.query().snapshot());
                if (mainMenu != null) {
                        mainMenu.updateSelection(controller.hasSelection());
                        mainMenu.updateHistory(controller.getUndoDescription() != null, controller.getUndoDescription(),
                                        controller.getRedoDescription() != null, controller.getRedoDescription());
                }
                Dimension required = new Dimension(
                                drawingContainer.getPreferredSize().width + 100,
                                drawingContainer.getPreferredSize().height + 100);
                if (!required.equals(scrollpane.getPreferredSize())) {
                    scrollpane.setPreferredSize(required);
                    pack();
                }
                repaint();
        }
}



