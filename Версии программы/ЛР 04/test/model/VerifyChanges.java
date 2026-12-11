package model;
import java.awt.Color;
import java.awt.Dimension;
import java.util.*;
import controller.DrawingController;
public final class VerifyChanges {
    public static void main(String[] args) {
        var c=new DrawingController();
        var events=new ArrayList<DrawingDiff>();
        Runnable stop=c.query().subscribe(events::add);
        var line=new Line(3,4,8,9,Color.BLACK);
        c.addShape(line);
        c.moveSelectedShapes(Set.of(line.id()),8,1);
        c.undo();
        c.newDrawing(new Dimension(200,150));
        c.addShape(line);
        if(events.size()!=5 || !events.get(0).added().equals(List.of(line))
            || !events.get(1).replaced().containsKey(line.id())
            || events.get(2).replaced().get(line.id())!=line
            || !events.get(3).removed().equals(List.of(line))
            || !events.get(4).order().equals(List.of(line.id()))) throw new AssertionError(events);
        stop.run(); c.undo();
        if(events.size()!=5) throw new AssertionError("unsubscribe");
        System.out.println("OK diff, order, document replacement, unsubscribe");
    }
}