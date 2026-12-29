package componenents.senzors;

import logic.Component;
import logic.Pin;

public class Bmi160 extends Component {

    public Bmi160(String name) {
        super(name, 20.0f, 4, 2);

        addPin("VIN", 5.0f, 0, 0);
        Pin vin = getPin("VIN");
        vin.addType("VCC");

        addPin("GND", 0f, 0, 1);
        Pin gnd = getPin("GND");
        gnd.addType("GND");

        addPin("SDA", 3.3f, 0, 3);
        Pin sda = getPin("SDA");
        sda.addType("SDA");

        addPin("SCL", 3.3f, 0, 2);
        Pin scl = getPin("SCL");
        scl.addType("SCL");
    }
}