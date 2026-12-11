package model;
import java.util.function.Consumer;
public interface DrawingQuery {
    Drawing snapshot();
    Runnable subscribe(Consumer<DrawingDiff> listener);
}