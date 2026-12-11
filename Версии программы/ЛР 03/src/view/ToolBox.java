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
import model.Tool;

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
    private final JToggleButton select;
    private final JToggleButton line;
    private final JToggleButton rectangle;
    private final JToggleButton circle;
    private final JToggleButton text;
    private final JButton colorbutton;
    private final JSpinner fontSpinner;
    private final JCheckBox fillBox;

    private Color color;
    private Tool tool = Tool.LINE;
    private boolean fill = false;

    public ToolBox(DrawingController c) {
        super("Tools", VERTICAL);
        this.c = c;
        color = Color.BLACK;

        select = new JToggleButton(new ImageIcon("img/cursor.png"));
        select.setToolTipText("Select and move shapes");
        line = new JToggleButton(new ImageIcon("img/line.png"));
        line.setToolTipText("Draw lines");
        rectangle = new JToggleButton(new ImageIcon("img/rectangle.png"));
        rectangle.setToolTipText("Draw squares and rectangles");
        circle = new JToggleButton(new ImageIcon("img/circle.png"));
        circle.setToolTipText("Draw circles and ellipses");
        text = new JToggleButton(new ImageIcon("img/text.png"));
        text.setToolTipText("Create text");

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

        select.addActionListener(this);
        line.addActionListener(this);
        rectangle.addActionListener(this);
        circle.addActionListener(this);
        text.addActionListener(this);
        colorbutton.addActionListener(this);

        add(Box.createRigidArea(new Dimension(10, 10)));
        add(new JLabel("Tools"));
        add(Box.createRigidArea(new Dimension(10, 10)));
        add(select);
        add(line);
        add(rectangle);
        add(circle);
        add(text);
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

        buttons = new ButtonGroup();
        buttons.add(select);
        buttons.add(line);
        buttons.add(circle);
        buttons.add(rectangle);
        buttons.add(text);
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source.equals(select)) {
            setTool(Tool.SELECT);
        } else if (source.equals(line)) {
            c.clearSelection();
            setTool(Tool.LINE);
        } else if (source.equals(rectangle)) {
            c.clearSelection();
            setTool(Tool.RECTANGLE);
        } else if (source.equals(circle)) {
            c.clearSelection();
            setTool(Tool.CIRCLE);
        } else if (source.equals(text)) {
            c.clearSelection();
            setTool(Tool.TEXT);
        } else if (source.equals(fillBox)) {
            fill = fillBox.isSelected();
        } else if (source.equals(colorbutton)) {
            new ColorDialog(this);
        }
    }

    private void setTool(Tool value) { tool = value; fillBox.setVisible(value != Tool.TEXT); }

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