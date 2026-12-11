package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import controller.DrawingController;


public class ToolBox extends JToolBar implements ActionListener, ChangeListener {

    private static final long serialVersionUID = 1L;

    class ColorDialog extends JDialog {
        private static final long serialVersionUID = 0;
        private final JColorChooser colorChooser = new JColorChooser();
        private final JButton okButton = new JButton("OK");
        private final JButton cancelButton = new JButton("Cancel");

        public ColorDialog(final ToolBox tb) {
            setTitle("Color Dialog");
            setLayout(new BorderLayout());
            add(colorChooser, BorderLayout.NORTH);
            JPanel jp = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            jp.add(okButton);
            jp.add(cancelButton);
            add(jp, BorderLayout.SOUTH);
            pack();
            okButton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent a) {
                    setVisible(false);
                    tb.setColor(colorChooser.getColor());
                    c.colorSelectedShapes(colorChooser.getColor());
                }
            });
            cancelButton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent a) {
                    setVisible(false);
                }
            });
            setVisible(true);
        }
    }

    private final DrawingController c;
    private final ButtonGroup buttons;
    private final JButton colorbutton;
    private final JSpinner fontSpinner;
    private final JCheckBox fillBox;

    private Color color;
    private Tool tool = Tool.LINE;
    private boolean fill = false;

    public ToolBox(DrawingController c) { this(c, Tool.values()); }

    ToolBox(DrawingController c, java.util.List<Tool> catalog) {
        super("Tools", VERTICAL);
        this.c = c;
        color = Color.BLACK;

        colorbutton = new JButton("");
        colorbutton.setPreferredSize(new Dimension(44, 44));
        colorbutton.setMaximumSize(new Dimension(44, 44));
        colorbutton.setBackground(Color.BLACK);
        colorbutton.setForeground(Color.BLACK);
        colorbutton.setToolTipText("Click to change drawing color");

        fontSpinner = new JSpinner(new SpinnerNumberModel(12, 6, 96, 1));
        fontSpinner.setPreferredSize(new Dimension(0, 20));
        fontSpinner.setMaximumSize(new Dimension(0, 20));
        fontSpinner.setMinimumSize(new Dimension(0, 20));
        fontSpinner.addChangeListener(this);

        colorbutton.addActionListener(this);

        add(Box.createRigidArea(new Dimension(10, 10)));
        add(new JLabel("Tools"));
        add(Box.createRigidArea(new Dimension(10, 10)));
        buttons = new ButtonGroup();
        for (Tool choice : catalog) addToolButton(choice);
        add(Box.createRigidArea(new Dimension(10, 10)));

        add(new JLabel("Color"));
        add(Box.createRigidArea(new Dimension(10, 10)));
        add(colorbutton);

        add(Box.createRigidArea(new Dimension(10, 10)));
        fillBox = new JCheckBox("Fill");
        fillBox.setToolTipText("Create filled rectangles and circles");
        fillBox.addActionListener(this);
        add(fillBox);
        add(Box.createRigidArea(new Dimension(10, 10)));

        add(new JLabel("Font"));
        add(Box.createRigidArea(new Dimension(10, 10)));

        JPanel jp = new JPanel(new BorderLayout());
        jp.add(fontSpinner, BorderLayout.NORTH);
        add(jp);


    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source.equals(fillBox)) {
            fill = fillBox.isSelected();
            if (tool == Tool.SELECT) c.fillSelection(fill);
        } else if (source.equals(colorbutton)) {
            new ColorDialog(this);
        }
    }

    void addToolButton(Tool choice) {
            var button = choice.button();
            button.setSelected(choice == tool);
            button.addActionListener(event -> {
                if (choice != Tool.SELECT) c.clearSelection();
                setTool(choice);
            });
            buttons.add(button);
            add(button);
    }

    private Runnable toolChanged = () -> {};
    void onToolChanged(Runnable listener) { toolChanged = listener; }
    private void setTool(Tool value) { tool = value; fillBox.setVisible(value != Tool.TEXT); toolChanged.run(); }

    Tool tool() { return tool; }

    public Color getColor() { return color; }

    public boolean getFill() { return fill; }

    public void setFill(boolean fill) { this.fill = fill; fillBox.setSelected(fill); }

    public int getFontSize() { return (Integer) fontSpinner.getValue(); }

    public void setColor(Color c) {
        this.color = c;
        colorbutton.setBackground(c);
    }

    public void setFontSize(int size) {
        fontSpinner.setValue(size);
    }

    @Override
    public void stateChanged(ChangeEvent arg0) {
        // размер шрифта применяется при создании новых Text
    }
}