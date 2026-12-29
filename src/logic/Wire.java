package logic;

import java.util.List;

public class Wire {
    private final List<Hole> path;
    private final Layer layer;
    private final String color;

    public Wire(List<Hole> path, Layer layer, String color) {
        if (path.size() < 2) throw new IllegalArgumentException("Two access points");
        this.path = List.copyOf(path);
        this.layer = layer;
        this.color = color;
    }

    public Hole startPoint() { return this.path.get(0); }
    public Hole endPoint() { return this.path.get(path.size() - 1); }

    public boolean isSolderedTo(Wire o) {
        return o.path.contains(startPoint()) || o.path.contains(endPoint()) ||
                this.path.contains(o.startPoint()) || this.path.contains(o.endPoint());
    }

    public List<Hole> getPath() { return path; }
    public Layer getLayer() { return layer; }
    public String getColor() { return color; }
}