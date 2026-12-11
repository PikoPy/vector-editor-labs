package model;

import java.awt.Color;
import java.awt.Font;
import java.awt.font.FontRenderContext;

public final class Text extends Shape {
    private static final FontRenderContext FONT_CONTEXT = new FontRenderContext(null, true, true);
    private final String text;
    private final Font font;

    public Text(int x, int y, int fontSize, String text, Color color) {
        super(x, y, x, y, color);
        if (text == null || text.isEmpty() || fontSize <= 0) {
            throw new IllegalArgumentException("Text and positive font size required");
        }
        this.text = text;
        this.font = new Font(Font.SANS_SERIF, Font.PLAIN, fontSize);
    }

    private Text(long id, int x, int y, String text, Font font, Color color) {
        super(id, x, y, x, y, color);
        this.text = text;
        this.font = font;
    }

    public int fontSize() { return font.getSize(); }
    @Override public boolean filled() { return true; }
    @Override String typeName() { return "текст"; }

    @Override public java.awt.Shape outline() {
        return font.layoutGlyphVector(FONT_CONTEXT, text.toCharArray(), 0, text.length(),
                Font.LAYOUT_LEFT_TO_RIGHT).getOutline(x1(), y1());
    }

    @Override Shape copy(int x1, int y1, int x2, int y2, Color color) {
        return new Text(id(), x1, y1, text, font, color);
    }
}
