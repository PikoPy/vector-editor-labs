package view.render;
import java.awt.Graphics2D;
import model.Shape;
public interface RenderSurface {
    void render(Graphics2D graphics, Shape shape, boolean selected);
}