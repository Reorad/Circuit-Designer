package componenents.sources;

import logic.Component;
import logic.Pin;

public class Battery extends Component {

    // 5V if you do not choose another voltage
    public Battery(String name) {
        this(name, 5f);
    }

    public Battery(String name, float voltage) {
        super(name,5f,10,10);

        addPin("V+", voltage, 9,4);
        Pin vin = getPin("V+");
        vin.addType("VCC");

        addPin("V-", 0f, 1,5);
        Pin vout = getPin("V-");
        vout.addType("GND");

    }

}
