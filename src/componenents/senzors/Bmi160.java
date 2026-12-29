package componenents.senzors;

import logic.Component;
import logic.Pin;

public class Bmi160 extends Component {

    public Bmi160(String name, int width, int height) {
        super(name, 20.0f, width, height);

        addPin("VIN", 5.0f, 4, 4);
        Pin vin = getPin("VIN");
        vin.addType("VCC");

        addPin("GND", 0f, 4, 6);
        Pin gnd = getPin("GND");
        gnd.addType("GND");

        addPin("SDA", 3.3f, 5 , 6);
        Pin sda = getPin("SDA");
        sda.addType("SDA");

        addPin("SCL", 3.3f, 6, 7);
        Pin scl = getPin("SCL");
        scl.addType("SCL");
    }
}