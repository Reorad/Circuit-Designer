package ui;

import logic.Component;
import logic.Hole;
import logic.Layer;
import logic.PerfBoard;
import logic.Pin;
import logic.Wire;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

// Draws the board and turns the mouse into calls on PerfBoard. All the rules stay in logic.
public class BoardPanel extends JPanel {

    public enum Tool { NONE, PLACE, WIRE, ERASE }

    private static final Color BACKGROUND = new Color(0xE9ECEA);
    private static final Color BOARD = new Color(0x1E7B4F);
    private static final Color BOARD_EDGE = new Color(0x145C3A);
    private static final Color PAD = new Color(0xCFD8CF);
    private static final Color DRILL = new Color(0x0F3D28);
    private static final Color BODY = new Color(0x23282D);
    private static final Color PIN = new Color(0xE8B84A);
    private static final Color GOOD = new Color(0x7CF0A8);
    private static final Color BAD = new Color(0xFF5A5F);

    private final PerfBoard board;
    private final MainWindow window;

    private Tool tool = Tool.NONE;
    private Layer side = Layer.TOP;
    private Part part;                                      // chosen in the parts menu
    private Component pending;                              // follows the mouse until it is placed
    private String color = WireColor.RED.getName();
    private String draftColor = color;                      // color of the wire being drawn
    private final List<Hole> corners = new ArrayList<>();   // corners of the wire being drawn
    private Hole hover;                                     // hole under the mouse

    public BoardPanel(PerfBoard board, MainWindow window) {
        this.board = board;
        this.window = window;
        setBackground(BACKGROUND);
        setPreferredSize(new Dimension(700, 700));
        setMinimumSize(new Dimension(420, 420));

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                hover = holeAt(e.getX(), e.getY());
                if (SwingUtilities.isRightMouseButton(e)) undoCorner();
                else if (SwingUtilities.isLeftMouseButton(e) && hover != null) click(hover);
                repaint();
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                hover = holeAt(e.getX(), e.getY());
                window.showHover(describe(hover));
                repaint();
            }

            @Override
            public void mouseDragged(MouseEvent e) { mouseMoved(e); }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = null;
                window.showHover(" ");
                repaint();
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    // ---------- called by the menu ----------

    public void choosePart(Part part) {
        cancel();
        tool = Tool.PLACE;
        this.part = part;
        pending = nextComponent();
        repaint();
    }

    public void chooseTool(Tool tool) {
        cancel();
        this.tool = tool;
        repaint();
    }

    public void chooseColor(String color) { this.color = color; }

    public void flip() {
        cancel();
        side = (side == Layer.TOP) ? Layer.BOTTOM : Layer.TOP;
        repaint();
    }

    public Layer getSide() { return side; }

    // drops the wire that is being drawn
    public void cancel() {
        corners.clear();
        repaint();
    }

    // ---------- clicks ----------

    private void click(Hole h) {
        switch (tool) {
            case PLACE -> place();
            case WIRE -> wireClick(h);
            case ERASE -> erase(h);
            case NONE -> window.showInfo("Pick a part or the wire tool on the left first.");
        }
    }

    private void place() {
        Hole corner = pendingCorner();
        try {
            if (board.PlaceOnBoard(pending, corner.row(), corner.col())) {
                window.showInfo(pending.getName() + " placed. Click again for another " + part.label() + ".");
                pending = nextComponent();
                window.boardChanged();
            } else {
                window.showError("There is no room for " + pending.getName() + " here.");
            }
        } catch (IllegalArgumentException e) {
            window.showError(e.getMessage());
        }
    }

    private void wireClick(Hole h) {
        if (corners.isEmpty()) {
            // a wire started from another wire keeps its color, so a bus has one color
            Wire touched = board.getWireAt(h, side);
            draftColor = (touched != null) ? touched.getColor() : color;
            corners.add(h);
            window.showInfo("Click to add corners. A pin ends the wire, or click the last hole again.");
        } else if (!h.equals(corners.get(corners.size() - 1))) {
            corners.add(h);
            if (board.getPinAt(h.row(), h.col()) != null) finishWire();
        } else if (corners.size() > 1) {
            finishWire();
        }
    }

    private void finishWire() {
        Wire wire = new Wire(Wire.line(corners.toArray(new Hole[0])), side, draftColor);
        try {
            board.addWire(wire);
        } catch (IllegalArgumentException e) {
            corners.remove(corners.size() - 1);     // keep the rest, so it can go somewhere else
            window.showError(e.getMessage());
            return;
        }
        corners.clear();

        List<Hole> loose = board.looseEnds(wire);
        if (loose.isEmpty()) window.showInfo("Wire added.");
        else window.showWarning("Wire added, but nothing is connected at " + where(loose.get(0)) + ".");
        window.boardChanged();
    }

    private void undoCorner() {
        if (!corners.isEmpty()) corners.remove(corners.size() - 1);
    }

    private void erase(Hole h) {
        Wire wire = board.getWireAt(h, side);
        Component c = board.getComponentAt(h.row(), h.col());
        if (wire != null) {
            board.removeWire(wire);
            window.showInfo("Wire removed.");
        } else if (c != null) {
            board.remove(c);
            window.showInfo(c.getName() + " removed. Its wires stay on the board.");
        }
        window.boardChanged();
    }

    // ---------- helpers ----------

    // U1, U2, S1 ... the first name that is still free
    private Component nextComponent() {
        int number = 1;
        while (isUsed(part.prefix() + number)) number++;
        return part.create().apply(part.prefix() + number);
    }

    private boolean isUsed(String name) {
        for (Component c : board.getComponents()) {
            if (c.getName().equals(name)) return true;
        }
        return false;
    }

    // the part hangs from the mouse by its top left corner, as seen on the screen
    private Hole pendingCorner() {
        int col = (side == Layer.BOTTOM) ? hover.col() - pending.getWidth() + 1 : hover.col();
        return new Hole(hover.row(), col);
    }

    private String describe(Hole h) {
        if (h == null) return " ";
        Pin p = board.getPinAt(h.row(), h.col());
        if (p == null) return where(h);
        return p.getOwner().getName() + "." + p.getName() + "  " + p.getMaxVoltage() + "V   " + where(h);
    }

    static String where(Hole h) { return "row " + h.row() + ", col " + h.col(); }

    // ---------- from holes to pixels and back ----------

    // the board always fits in the panel
    private double cell() {
        return Math.min(getWidth() - 40, getHeight() - 40) / (Math.max(board.getRows(), board.getCols()) + 1.0);
    }

    private double left() { return (getWidth() - board.getCols() * cell()) / 2; }
    private double top() { return (getHeight() - board.getRows() * cell()) / 2; }

    // the back is seen in the mirror; the same formula works in both directions
    private int mirror(int col) { return (side == Layer.BOTTOM) ? board.getCols() - 1 - col : col; }

    private double centerX(Hole h) { return left() + (mirror(h.col()) + 0.5) * cell(); }
    private double centerY(Hole h) { return top() + (h.row() + 0.5) * cell(); }

    private Hole holeAt(int x, int y) {
        int col = (int) Math.floor((x - left()) / cell());
        int row = (int) Math.floor((y - top()) / cell());
        if (row < 0 || row >= board.getRows() || col < 0 || col >= board.getCols()) return null;
        return new Hole(row, mirror(col));
    }

    // ---------- drawing ----------

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        drawBoard(g);
        for (Wire w : board.getWires()) {
            if (w.getLayer() != side) drawWire(g, w.getPath(), WireColor.of(w.getColor()), 0.12, 0.35f);
        }
        for (Component c : board.getComponents()) drawBody(g, c, board.getPosition(c), BODY, 1f);
        for (Wire w : board.getWires()) {
            if (w.getLayer() == side) drawWire(g, w.getPath(), WireColor.of(w.getColor()), 0.3, 1f);
        }
        for (Component c : board.getComponents()) drawPins(g, c, board.getPosition(c));

        drawTool(g);
        g.dispose();
    }

    private void drawBoard(Graphics2D g) {
        double c = cell(), edge = c / 2;
        Shape shape = new RoundRectangle2D.Double(left() - edge, top() - edge,
                board.getCols() * c + 2 * edge, board.getRows() * c + 2 * edge, c * 0.6, c * 0.6);
        g.setColor(BOARD);
        g.fill(shape);
        g.setColor(BOARD_EDGE);
        g.setStroke(new BasicStroke(2f));
        g.draw(shape);

        for (int r = 0; r < board.getRows(); r++) {
            for (int k = 0; k < board.getCols(); k++) {
                Hole h = new Hole(r, k);
                fillSquare(g, h, 0.56, PAD);
                fillSquare(g, h, 0.26, DRILL);
            }
        }
    }

    private void fillSquare(Graphics2D g, Hole h, double size, Color fill) {
        double s = cell() * size;
        g.setColor(fill);
        g.fill(new Rectangle2D.Double(centerX(h) - s / 2, centerY(h) - s / 2, s, s));
    }

    private Shape bodyShape(Component c, Hole corner) {
        double size = cell();
        int leftCol = Math.min(mirror(corner.col()), mirror(corner.col() + c.getWidth() - 1));
        return new RoundRectangle2D.Double(left() + leftCol * size + 1, top() + corner.row() * size + 1,
                c.getWidth() * size - 2, c.getHeight() * size - 2, size * 0.35, size * 0.35);
    }

    private void drawBody(Graphics2D g, Component c, Hole corner, Color fill, float alpha) {
        Composite before = g.getComposite();
        // from the back you look through the board, so the body is only a shadow
        float seen = (side == Layer.BOTTOM) ? alpha * 0.55f : alpha;
        g.setComposite(AlphaComposite.SrcOver.derive(seen));
        g.setColor(fill);
        g.fill(bodyShape(c, corner));
        g.setComposite(before);
    }

    private void drawPins(Graphics2D g, Component c, Hole corner) {
        for (Pin p : c.getListPins()) {
            Hole h = new Hole(corner.row() + p.getRow(), corner.col() + p.getCol());
            fillSquare(g, h, 0.6, PIN);
            fillSquare(g, h, 0.24, DRILL);
            drawPinName(g, p, h);
        }
        drawName(g, c, corner);
    }

    // writes the name next to the pin, on the side where the body is empty
    private void drawPinName(Graphics2D g, Pin p, Hole h) {
        double c = cell();
        g.setFont(getFont().deriveFont(Font.BOLD, (float) (c * 0.34)));
        g.setColor(Color.WHITE);
        double width = g.getFontMetrics().stringWidth(p.getName());
        double x = centerX(h), y = centerY(h), baseline = c * 0.12;

        int toRight = (side == Layer.BOTTOM) ? -1 : 1;      // real column step for one step right on screen
        if (isEmptyBody(p, h.row(), h.col() + toRight)) x += c * 0.4;
        else if (isEmptyBody(p, h.row(), h.col() - toRight)) x -= c * 0.4 + width;
        else {
            x -= width / 2;
            y += isEmptyBody(p, h.row() + 1, h.col()) ? c * 0.75 : -c * 0.75;
        }
        g.drawString(p.getName(), (float) x, (float) (y + baseline));
    }

    private boolean isEmptyBody(Pin p, int row, int col) {
        if (row < 0 || row >= board.getRows() || col < 0 || col >= board.getCols()) return false;
        return board.getComponentAt(row, col) == p.getOwner() && board.getPinAt(row, col) == null;
    }

    private void drawName(Graphics2D g, Component c, Hole corner) {
        double size = cell();
        Rectangle2D body = bodyShape(c, corner).getBounds2D();
        g.setFont(getFont().deriveFont(Font.BOLD, (float) (size * 0.42)));
        double width = g.getFontMetrics().stringWidth(c.getName()) + size * 0.4;
        // above the part, or below it when it sits on the first row
        double y = (corner.row() > 0) ? body.getY() - size * 0.62 : body.getMaxY() + size * 0.04;
        g.setColor(BODY);
        g.fill(new RoundRectangle2D.Double(body.getX(), y, width, size * 0.58, size * 0.25, size * 0.25));
        g.setColor(Color.WHITE);
        g.drawString(c.getName(), (float) (body.getX() + size * 0.2), (float) (y + size * 0.44));
    }

    private void drawWire(Graphics2D g, List<Hole> path, Color fill, double thickness, float alpha) {
        double c = cell();
        Path2D line = new Path2D.Double();
        line.moveTo(centerX(path.get(0)), centerY(path.get(0)));
        for (Hole h : path) line.lineTo(centerX(h), centerY(h));

        Composite before = g.getComposite();
        g.setComposite(AlphaComposite.SrcOver.derive(alpha));
        g.setColor(BOARD_EDGE.darker());
        g.setStroke(new BasicStroke((float) (c * (thickness + 0.1)), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(line);
        g.setColor(fill);
        g.setStroke(new BasicStroke((float) (c * thickness), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(line);
        // solder at both ends
        fillSquare(g, path.get(0), thickness + 0.2, fill);
        fillSquare(g, path.get(path.size() - 1), thickness + 0.2, fill);
        g.setComposite(before);
    }

    // what would happen if you clicked now
    private void drawTool(Graphics2D g) {
        if (tool == Tool.WIRE && !corners.isEmpty()) {
            List<Hole> points = new ArrayList<>(corners);
            if (hover != null) points.add(hover);
            drawWire(g, Wire.line(points.toArray(new Hole[0])), WireColor.of(draftColor), 0.3, 0.7f);
        }
        if (hover == null) return;

        if (tool == Tool.PLACE) {
            Hole corner = pendingCorner();
            boolean fits = board.canPlace(pending, corner.row(), corner.col());
            drawBody(g, pending, corner, BODY, 0.7f);
            outline(g, bodyShape(pending, corner), fits ? GOOD : BAD);
            for (Pin p : pending.getListPins()) {
                Hole h = new Hole(corner.row() + p.getRow(), corner.col() + p.getCol());
                fillSquare(g, h, 0.6, PIN);
            }
        } else if (tool == Tool.ERASE) {
            Wire wire = board.getWireAt(hover, side);
            Component c = board.getComponentAt(hover.row(), hover.col());
            if (wire != null) {
                // white border, so it is visible on a red wire too
                drawWire(g, wire.getPath(), Color.WHITE, 0.5, 1f);
                drawWire(g, wire.getPath(), BAD, 0.2, 1f);
            } else if (c != null) outline(g, bodyShape(c, board.getPosition(c)), BAD);
        } else {
            double c = cell();
            outline(g, new Rectangle2D.Double(centerX(hover) - c * 0.42, centerY(hover) - c * 0.42,
                    c * 0.84, c * 0.84), Color.WHITE);
        }
    }

    private void outline(Graphics2D g, Shape shape, Color line) {
        g.setColor(line);
        g.setStroke(new BasicStroke(2.5f));
        g.draw(shape);
    }
}
