package view;
import controller.*;
import model.*;
import javax.swing.*;
import java.awt.Point;
public final class VerifyPathInput {
    public static void main(String[] args) throws Exception { SwingUtilities.invokeAndWait(VerifyPathInput::verify); }
    private static void verify() {
        var c=new DrawingController(); var tools=new ToolBox(c);
        var panel=new DrawingPanel(); var mouse=new MouseListener(c,tools,panel);
        for(var item:tools.getComponents()) if(item instanceof JToggleButton b && "Многоугольник".equals(b.getText())) b.doClick();
        for(int i=0;i<2;i++) click(mouse,panel,i);
        key(panel,"ENTER"); if(c.getDrawing().nShapes()!=0) throw new AssertionError("minimum");
        key(panel,"ESCAPE"); click(mouse,panel,1); key(panel,"ENTER");
        if(c.getDrawing().nShapes()!=0) throw new AssertionError("escape");
        click(mouse,panel,2); click(mouse,panel,3); key(panel,"ENTER");
        var done=c.getDrawing();
        if(done.nShapes()!=1 || !(done.iterator().next() instanceof PathShape)) throw new AssertionError("commit");
        c.undo(); if(c.getDrawing().nShapes()!=0) throw new AssertionError("undo");
        c.redo(); if(c.getDrawing()!=done) throw new AssertionError("redo");
        System.out.println("OK vertex input, minimum, Escape, Enter, undo and redo");
    }
    private static void click(MouseListener m,DrawingPanel p,int i) {
        m.mousePressed(VerifyLab3.event(p,java.awt.event.MouseEvent.MOUSE_PRESSED,10*i,i*i,1));
    }
    private static void key(DrawingPanel p,String k) { p.getActionMap().get(k).actionPerformed(null); }
}