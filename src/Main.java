import componenents.controlers.Esp32;
import componenents.senzors.Bmi160;
import logic.Component;
import logic.Pin;
import logic.Wire;

public class Main {
    public static void main(String[] args) {
        Component esp = new Esp32("U1", 22, 22);
        Component bmi = new Bmi160("S1", 11, 11);

        esp.PrintPinTypes();
        bmi.PrintPinTypes();
        System.out.println("Pret total: " + (esp.getPrice() + bmi.getPrice()));
    }

}