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

    public boolean PlaceOnBoard(Component c, int row, int col) {

        if(row < 0 || col < 0) return false;
        if(row + c.getHeight() > CompBoard.length || col + c.getWidth() > CompBoard[0].length) return false;

        // to not place a componnet on top of a component
        for(int r=row; r<row + c.getHeight(); r++) {
            for(int k = col; k<col + c.getWidth(); k++) {
                if(CompBoard[r][k] != null){
                    return false;
                }
            }
        }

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

        return true;
    }


    public void addWire(Wire wire) {
        wires.add(wire);
        List<Pin> net = connectedPins(wire);
        for (Pin a : net) {
            for (Pin b : net) {
                if (!ConnectionValidator.canConnect(a, b)) {
                    wires.remove(wire);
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
