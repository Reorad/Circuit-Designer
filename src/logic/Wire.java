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

    // gets path from a LINE X,Y to another LINE X,Y for mouse it will be fine since HOLE will receive
    // multiple Holes gotten from mouse event holder
    public static List<Hole> line(Hole... points) {
        List<Hole> path = new java.util.ArrayList<>();
        path.add(points[0]);
        int r = points[0].row(), c = points[0].col();
        for (Hole nextPoint : points) {
            while (r != nextPoint.row() || c != nextPoint.col()) {
                // columns -> left right
                if (c < nextPoint.col()) {
                    c++;                // right
                } else if (c > nextPoint.col()) {
                    c--;                // left
                } else if (r < nextPoint.row()) {
                    r++;                // down
                } else {
                    r--;                // up
                }
                path.add(new Hole(r, c));
            }
        }
        return path;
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