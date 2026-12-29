package componenents.controlers;

import logic.Component;
import logic.Pin;


public class Esp32 extends Component {

    public Esp32(String name) {
        super(name, 35.0f, 4, 3);

        addPin("GPIO21", 3.3f, 0, 0);
        Pin gpio21 = getPin("GPIO21");
        gpio21.addType("GPIO");
        gpio21.addType("SDA");

        addPin("GPIO22", 3.3f, 1, 0);
        Pin gpio22 = getPin("GPIO22");
        gpio22.addType("GPIO");
        gpio22.addType("SCL");

        addPin("GPIO2", 3.3f, 2, 0);
        Pin gpio2 = getPin("GPIO2");
        gpio2.addType("GPIO");

        addPin("VIN", 5.0f, 0, 3);
        Pin vin = getPin("VIN");
        vin.addType("VCC");

        addPin("3V3", 3.3f, 1, 3);
        Pin v3 = getPin("3V3");
        v3.addType("VCC");

        addPin("GND", 0f, 2, 3);
        Pin gnd = getPin("GND");
        gnd.addType("GND");
    }
}
