package componenents.senzors;

import logic.Component;
import logic.Pin;

public class Bmi160 extends Component {

    public Bmi160(String name) {
        super(name, 20.0f);

        addPin("VIN", 5.0f);
        Pin vin = getPin("VIN");
        vin.addType("VCC");

        addPin("GND", 0f);
        Pin gnd = getPin("GND");
        gnd.addType("GND");

        addPin("SDA", 3.3f);
        Pin sda = getPin("SDA");
        sda.addType("SDA");

        addPin("SCL", 3.3f);
        Pin scl = getPin("SCL");
        scl.addType("SCL");
    }
}