package model;
import java.util.*;
public record DrawingDiff(List<Shape> added, List<Shape> removed, Map<Long,Shape> replaced, List<Long> order) {
    public DrawingDiff {
        added=List.copyOf(added); removed=List.copyOf(removed);
        replaced=Map.copyOf(replaced); order=List.copyOf(order);
    }
    public static DrawingDiff between(Drawing before, Drawing after) {
        var old = new LinkedHashMap<Long,Shape>();
        var added = new ArrayList<Shape>();
        var replaced = new LinkedHashMap<Long,Shape>();
        var order = new ArrayList<Long>();
        for (Shape entry:before) old.put(entry.id(),entry);
        for (Shape entry:after) {
            Shape previous=old.remove(entry.id());
            order.add(entry.id());
            if (previous==null) added.add(entry);
            else if (previous!=entry) replaced.put(entry.id(),entry);
        }
        return new DrawingDiff(added,new ArrayList<>(old.values()),replaced,order);
    }
}