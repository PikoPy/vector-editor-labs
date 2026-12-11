package model;
import java.util.*;
import java.util.function.Consumer;
final class ChangePublisher {
    private final List<Consumer<DrawingDiff>> listeners=new ArrayList<>();
    Runnable subscribe(Consumer<DrawingDiff> listener) {
        listeners.add(Objects.requireNonNull(listener));
        return () -> listeners.remove(listener);
    }
    void publish(DrawingDiff diff) {
        for (var listener:List.copyOf(listeners)) listener.accept(diff);
    }
}