package componenents.controlers;

import logic.Component;
import logic.Pin;


public class Esp32 extends Component {

    private String componentName;

    public Esp32(String name) {
        super(name, 35.0f);

        addPin("GPIO21", 3.3f);
        Pin gpio21 = getPin("GPIO21");
        gpio21.addType("GPIO");
        gpio21.addType("SDA");

        addPin("GPIO22", 3.3f);
        Pin gpio22 = getPin("GPIO22");
        gpio22.addType("GPIO");
        gpio22.addType("SCL");

        addPin("3V3", 3.3f);
        Pin v3 = getPin("3V3");
        v3.addType("VCC");

        addPin("GND", 0f);
        Pin gnd = getPin("GND");
        gnd.addType("GND");
    }

}