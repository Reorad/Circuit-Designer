import componenents.controlers.Esp32;
import componenents.senzors.Bmi160;
import logic.*;

public class Main {
    public static void main(String[] args) {
        PerfBoard board = new PerfBoard(25, 25);

        Component esp = new Esp32("U1");
        Component bmi = new Bmi160("S1");
        board.PlaceOnBoard(esp, 5, 5);
        board.PlaceOnBoard(bmi, 12, 14);

        connectAll(board);
        printBoth(board);
        testShortCircuit(board);
    }

    private static void connectAll(PerfBoard board) {
        // 3V3 -> VIN
        connect(board, Layer.TOP, "red",
                new Hole(6, 8), new Hole(6, 14), new Hole(12, 14));
        // GND -> GND
        connect(board, Layer.BOTTOM, "black",
                new Hole(7, 8), new Hole(14, 8), new Hole(14, 15), new Hole(12, 15));
        // SDA -> SDA
        connect(board, Layer.TOP, "blue",
                new Hole(5, 5), new Hole(5, 4), new Hole(16, 4), new Hole(16, 17), new Hole(12, 17));
    }

    private static void connect(PerfBoard board, Layer layer, String color, Hole... corners) {
        board.addWire(new Wire(Wire.line(corners), layer, color));
    }

    private static void printBoth(PerfBoard board) {
        System.out.println("Top");
        board.print(Layer.TOP);
        System.out.println("Bottom");
        board.print(Layer.BOTTOM);
    }

    private static void testShortCircuit(PerfBoard board) {
        try {
            connect(board, Layer.TOP, "red", new Hole(6, 8), new Hole(7, 8));   // 3V3 -> GND
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}