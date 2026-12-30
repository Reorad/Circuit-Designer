package ui;

import java.awt.Color;

// Wire keeps its color as text, here the text becomes a color on the screen.
public enum WireColor {
    RED(0xE5383B), BLACK(0x1B1B1E), BLUE(0x2F7DE1), YELLOW(0xF5C518), ORANGE(0xF3722C), WHITE(0xF4F4F0);

    private final Color color;

    WireColor(int rgb) { this.color = new Color(rgb); }

    public Color getColor() { return color; }
    public String getName() { return name().toLowerCase(); }

    public static Color of(String name) {
        for (WireColor w : values()) {
            if (w.getName().equals(name)) return w.color;
        }
        return Color.GRAY;
    }
}
