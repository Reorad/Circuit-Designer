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
        for(int r=0; r<row + c.getHeight(); r++) {
            for(int k = 0; k<col + c.getWidth(); k++) {
                if(CompBoard[r][k] != null){
                    return false;
                }
            }
        }

        // place a component aka mark it

        for(int r=0; r<row + c.getHeight(); r++) {
            for(int k = 0; k<col + c.getWidth(); k++) {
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
                            "Legatura interzisa: " + a.getName() + " - " + b.getName());
                }
            }
        }
    }

    public List<Pin> connectedPins(Wire first) {
        List<Wire> net = new ArrayList<>(List.of(first));
        for (int i = 0; i < net.size(); i++)          // lista crește pe parcurs
            for (Wire w : wires)
                if (!net.contains(w) && net.get(i).isSolderedTo(w)) net.add(w);

        List<Pin> result = new ArrayList<>();
        for (Wire w : net) {
            for (Hole h : List.of(w.startPoint(), w.endPoint())) {
                Pin p = PinBoard[h.row()][h.col()];
                if (p != null && !result.contains(p)) result.add(p);
            }
        }
        return result;
    }

}
