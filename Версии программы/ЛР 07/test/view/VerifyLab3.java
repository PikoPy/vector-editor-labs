package view;

import controller.DrawingController;
import model.*;
import javax.swing.*;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class VerifyLab3 {
    static int checks;
    static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
        checks++;
        System.out.println("OK " + message);
    }
    static List<Long> ids(Drawing d) {
        List<Long> ids = new ArrayList<>();
        for (Shape s : d) ids.add(s.id());
        return ids;
    }
    static MouseEvent event(DrawingPanel panel, int id, int x, int y, int button) {
        return new MouseEvent(panel,id,0,
                button==0 ? InputEvent.BUTTON1_DOWN_MASK : 0,x,y,1,false,button);
    }
    static void verify() {
        var c = new DrawingController();
        var panel = new DrawingPanel();
        var tools = new ToolBox(c);
        var mouse = new MouseListener(c,tools,panel);
        panel.setSize(300,220);
        c.addListener(() -> {
            mouse.discardPreview();
            panel.showDrawing(c.getDrawing(),c.selectedIds());
        });
        var empty = c.getDrawing();
        mouse.mousePressed(event(panel,MouseEvent.MOUSE_PRESSED,10,10,1));
        mouse.mouseDragged(event(panel,MouseEvent.MOUSE_DRAGGED,60,55,0));
        check(c.getDrawing()==empty && c.getUndoDescription()==null,"creation preview has no history or state change");
        mouse.mouseReleased(event(panel,MouseEvent.MOUSE_RELEASED,60,55,1));
        var one=c.getDrawing();
        check(one.nShapes()==1 && one.iterator().next().outline().getBounds().width==50,"release commits final geometry");
        c.undo();
        check(c.getDrawing()==empty && c.getUndoDescription()==null,"creation uses exactly one revision");
        c.redo();
        check(c.getDrawing()==one,"redo restores the original immutable snapshot");
        var a = new Rectangle(80,10,110,40,true,Color.RED);
        var b = new Circle(120,10,150,40,true,Color.GREEN);
        var text = new Text(156,40,16,"Text",Color.BLACK);
        c.addShape(a);
        c.addShape(b);
        c.addShape(text);
        Drawing ordered = c.getDrawing();
        Dimension escaped=ordered.getSize();
        escaped.setSize(1,1);
        check(ordered.getSize().width==500,"canvas dimensions are defensive");
        var it=ordered.iterator();
        it.next();
        boolean rejected=false;
        try { it.remove(); } catch(UnsupportedOperationException ex) { rejected=true; }
        check(rejected,"iterator cannot remove a committed shape");
        var image=new BufferedImage(300,220,BufferedImage.TYPE_INT_ARGB);
        var g=image.createGraphics();
        var bounds=text.outline().getBounds();
        panel.paint(g);
        panel.paint(g);
        g.dispose();
        check(c.getDrawing()==ordered && text.outline().getBounds().equals(bounds),"painting text never mutates model");
        c.selectAt(new Point(90,20),false);
        c.selectAt(new Point(130,20),true);
        c.deleteSelectedShapes();
        check(ids(c.getDrawing()).equals(List.of(one.iterator().next().id(),text.id())),"group delete removes only selected figures");
        c.undo();
        check(c.getDrawing()==ordered && ids(c.getDrawing()).equals(ids(ordered)),"undo delete restores z-order");
        c.redo();
        check(c.getDrawing().nShapes()==2,"redo restores deletion");
        c.undo();
        for (var component : tools.getComponents()) {
            if (component instanceof JToggleButton btt && "Select and move shapes".equals(btt.getToolTipText())) {
                btt.doClick();
            }
        }
        c.selectAt(new Point(130,20),true);
        c.selectAt(new Point(90,20),false);
        c.selectAt(new Point(130,20),true);
        mouse.mousePressed(event(panel,MouseEvent.MOUSE_PRESSED,90,20,1));
        mouse.mouseDragged(event(panel,MouseEvent.MOUSE_DRAGGED,100,35,0));
        check(c.getDrawing()==ordered && c.getRedoDescription()!=null,"move preview leaves model and redo unchanged");
        mouse.mouseReleased(event(panel,MouseEvent.MOUSE_RELEASED,110,35,1));
        var moved=c.getDrawing();
        check(moved.getShapeAt(new Point(110,35)).id()==a.id()
            && moved.getShapeAt(new Point(150,35)).id()==b.id()
            && a.outline().getBounds().x==80,"group move preserves identities and old coordinates");
        check(c.getRedoDescription()==null,"new committed move drops old redo branch");
        c.undo();
        check(c.getDrawing()==ordered,"one undo restores the entire group");
        c.redo();
        check(c.getDrawing()==moved,"one redo restores the entire group");
        c.moveSelectedShapes(Set.of(a.id()),0,0);
        check(c.getDrawing()==moved,"zero delta does not add a revision");
        c.selectAt(new Point(110,35),false);
        c.selectAt(new Point(150,35),true);
        c.colorSelectedShapes(Color.BLUE);
        check(c.getDrawing().getShapeAt(new Point(110,35)).getColor().equals(Color.BLUE)
            && c.getDrawing().getShapeAt(new Point(150,35)).getColor().equals(Color.BLUE),"color change is grouped");
        c.undo();
        check(c.getDrawing()==moved,"one undo restores previous colors");
        c.newDrawing(new Dimension(200,150));
        check(c.getDrawing().nShapes()==0 && c.getUndoDescription()==null && c.getRedoDescription()==null,
            "new document starts with separate history");
        check(!Shape.class.isSealed() && Shape.class.getConstructors().length == 0,
            "figure types can be added inside the model package");
        check(List.of(Drawing.class,Shape.class,Rectangle.class,Circle.class,Line.class,Text.class)
            .stream().flatMap(k -> java.util.Arrays.stream(k.getDeclaredFields()))
            .allMatch(f -> Modifier.isPrivate(f.getModifiers()) && Modifier.isFinal(f.getModifiers())),
            "figure and snapshot fields are private final");
    }
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(VerifyLab3::verify);
        System.out.println("Passed " + checks + " checks");
    }
}

