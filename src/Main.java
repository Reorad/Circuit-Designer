import componenents.controlers.Esp32;
import componenents.senzors.Bmi160;
import logic.Component;
import logic.Pin;
import logic.Wire;

public class Main {
    public static void main(String[] args) {
        Component esp = new Esp32("U1");
        Component bmi = new Bmi160("S1");

        esp.PrintPinTypes();
        bmi.PrintPinTypes();

        new Wire(esp.getPin("GPIO21"), bmi.getPin("SDA"));
        System.out.println("Fir SDA ok");

        new Wire(esp.getPin("3V3"), bmi.getPin("GND"));

        check(esp.getPin("GPIO21"), bmi.getPin("SDA"), "SDA");
        check(esp.getPin("GPIO22"), bmi.getPin("SCL"), "SCL");
        check(esp.getPin("GPIO22"), bmi.getPin("SDA"), "SDA");

        System.out.println("Pret total: " + (esp.getPrice() + bmi.getPrice()));
    }



    private static void check(Pin a, Pin b, String type) {
        boolean ok = a.supports(type) && b.supports(type);
        if(ok){
            System.out.println(a.getName() + " -> " + b.getName() + " : " + " ok ");
        }
        else {
            System.out.println(a.getName() + " -> " + b.getName() + " : " + " nu ai voie sefule ");
        }
    }
}