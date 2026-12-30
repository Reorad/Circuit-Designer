package logic;
import java.util.ArrayList;
import java.util.List;

public class PerfBoard {

    private final Component[][] CompBoard;
    private final Pin[][] PinBoard;
    private final List<Wire> wires = new ArrayList<>();


    public PerfBoard(int rows, int cols) {
        CompBoard = new Component[rows][cols];
        PinBoard = new Pin[rows][cols];
    }

    // true if the component fits here and is not already on the board
    public boolean canPlace(Component c, int row, int col) {

        if(row < 0 || col < 0) return false;
        if(row + c.getHeight() > CompBoard.length || col + c.getWidth() > CompBoard[0].length) return false;
        if(getComponents().contains(c)) return false;

        // to not place a componnet on top of a component
        for(int r=row; r<row + c.getHeight(); r++) {
            for(int k = col; k<col + c.getWidth(); k++) {
                if(CompBoard[r][k] != null){
                    return false;
                }
            }
        }
        return true;
    }

    // returns false if there is no room, throws if a pin lands on a wire it is not allowed to touch
    public boolean PlaceOnBoard(Component c, int row, int col) {

        if(!canPlace(c, row, col)) return false;

        // place a component aka mark it

        for(int r=row; r<row + c.getHeight(); r++) {
            for(int k = col; k<col + c.getWidth(); k++) {
                CompBoard[r][k] = c;
            }
        }

        // place pins
        List <Pin> pins = c.getListPins();

        for(int i=0; i<pins.size(); i++){
            Pin p = pins.get(i);
            PinBoard[row+p.getRow()][col+p.getCol()] = p;
        }

        // a pin can land on the end of a wire that is already on the board
        try {
            for (Wire w : wires) checkNet(w);
        } catch (IllegalArgumentException e) {
            remove(c);
            throw e;
        }
        return true;
    }

    // the wires stay on the board, only the component is taken off
    public void remove(Component c) {
        for (int r = 0; r < getRows(); r++) {
            for (int k = 0; k < getCols(); k++) {
                if (CompBoard[r][k] == c) {
                    CompBoard[r][k] = null;
                    PinBoard[r][k] = null;
                }
            }
        }
    }


    public void addWire(Wire wire) {
        for (Hole h : wire.getPath()) {
            if (h.row() < 0 || h.row() >= getRows() || h.col() < 0 || h.col() >= getCols()) {
                throw new IllegalArgumentException("Wire goes off the board: " + h);
            }
        }

        wires.add(wire);
        try {
            checkNet(wire);
        } catch (IllegalArgumentException e) {
            wires.remove(wire);
            throw e;
        }
    }

    public void removeWire(Wire wire) {
        wires.remove(wire);
    }

    // throws if two pins linked by this wire are not allowed to touch
    private void checkNet(Wire wire) {
        List<Pin> net = connectedPins(wire);
        for (Pin a : net) {
            for (Pin b : net) {
                if (!ConnectionValidator.canConnect(a, b)) {
                    throw new IllegalArgumentException(
                            "Not allowed: " + a.getName() + " - " + b.getName());
                }
            }
        }
    }

    // this gets a wire from a middle of another wire
    public List<Pin> connectedPins(Wire first) {
        List<Wire> net = new ArrayList<>(List.of(first));
        for (int i = 0; i < net.size(); i++)
            for (Wire w : wires)
                if (!net.contains(w) && net.get(i).isSolderedTo(w)) net.add(w);

        // unique list
        List<Pin> result = new ArrayList<>();
        for (Wire w : net) {
            for (Hole h : List.of(w.startPoint(), w.endPoint())) {
                Pin p = PinBoard[h.row()][h.col()];
                if (p != null && !result.contains(p)) result.add(p);
            }
        }
        return result;
    }

    // every other pin this pin is linked to
    public List<Pin> connectedTo(Pin pin) {
        for (Wire w : wires) {
            List<Pin> net = connectedPins(w);
            if (net.contains(pin)) {
                net.remove(pin);
                return net;
            }
        }
        return new ArrayList<>();
    }

    // the ends of this wire that touch no pin and no other wire
    public List<Hole> looseEnds(Wire wire) {
        List<Hole> result = new ArrayList<>();
        for (Hole h : List.of(wire.startPoint(), wire.endPoint())) {
            boolean touches = getPinAt(h.row(), h.col()) != null;
            for (Wire other : wires) {
                if (other != wire && other.getPath().contains(h)) touches = true;
            }
            if (!touches) result.add(h);
        }
        return result;
    }

    //Getter functions
    public int getRows() { return CompBoard.length; }
    public int getCols() { return CompBoard[0].length; }
    public Component getComponentAt(int row, int col) { return CompBoard[row][col]; }
    public Pin getPinAt(int row, int col) { return PinBoard[row][col]; }
    public List<Wire> getWires() { return List.copyOf(wires); }

    public List<Component> getComponents() {
        List<Component> result = new ArrayList<>();
        for (Component[] line : CompBoard) {
            for (Component c : line) {
                if (c != null && !result.contains(c)) result.add(c);
            }
        }
        return result;
    }

    // top left hole of the component, null if it is not on the board
    public Hole getPosition(Component c) {
        for (int r = 0; r < getRows(); r++) {
            for (int k = 0; k < getCols(); k++) {
                if (CompBoard[r][k] == c) return new Hole(r, k);
            }
        }
        return null;
    }

    // the wire seen in this hole on this side, the newest one if more overlap
    public Wire getWireAt(Hole h, Layer side) {
        for (int i = wires.size() - 1; i >= 0; i--) {
            Wire w = wires.get(i);
            if (w.getLayer() == side && w.getPath().contains(h)) return w;
        }
        return null;
    }


    public void print(Layer side) {
        List<Component> seen = new ArrayList<>();
        for (int r = 0; r < CompBoard.length; r++) {
            // get mirror
            for (int screenCol = 0; screenCol < CompBoard[0].length; screenCol++) {
                int k ;
                if(side == Layer.BOTTOM){
                    k = CompBoard[0].length - 1-screenCol;
                }
                else{
                    k = screenCol;
                }
                Component c = CompBoard[r][k];
                if (c != null && !seen.contains(c))
                    seen.add(c);

                Pin p = PinBoard[r][k];
                int wire = wireAt(new Hole(r, k), side);
                String cell = "  ";
                if (p != null) cell = "p" + (p.getOwner().getListPins().indexOf(p) + 1);
                else if (wire > 0) cell = "w" + wire;
                else if (c != null) cell = "c" + (seen.indexOf(c) + 1);

                System.out.printf("%-3s", cell);
            }
            System.out.println();
        }
    }

    private int wireAt(Hole h, Layer side) {
        for (int i = 0; i < wires.size(); i++) {
            Wire w = wires.get(i);
            if (w.getLayer() == side && w.getPath().contains(h)) return i + 1;
        }
        return 0;
    }

}
