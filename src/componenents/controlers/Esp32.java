package componenents.controlers;

import logic.Component;
import logic.Pin;


public class Esp32 extends Component {

    private String componentName;

    public Esp32(String name, int width, int height) {
        super(name, 35.0f, width, height);

        addPin("GPIO21", 3.3f, 0, 0);
        Pin gpio21 = getPin("GPIO21");
        gpio21.addType("GPIO");
        gpio21.addType("SDA");

        addPin("GPIO22", 3.3f, 0 , 1);
        Pin gpio22 = getPin("GPIO22");
        gpio22.addType("GPIO");
        gpio22.addType("SCL");

        addPin("3V3", 3.3f, 1, 1);
        Pin v3 = getPin("3V3");
        v3.addType("VCC");

        addPin("GND", 0f, 2 , 2);
        Pin gnd = getPin("GND");
        gnd.addType("GND");
    }

}