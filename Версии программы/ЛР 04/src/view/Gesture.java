package view;

import java.awt.Point;

/** A single active Swing input mode, with an optional multi-click draft. */
interface Gesture {
    void press(Point point, boolean extendSelection);
    default void drag(Point point) {}
    default void release(Point point) {}
    default void move(Point point) {}
    default void finish() {}
    default void cancel() {}
}
