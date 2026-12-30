package componenents.sources;

import logic.Component;
import logic.Pin;

public class Battery extends Component {

    public Battery(String name) {
        super(name,5f,10,10);

        addPin("V+", 5f, 0,4);
        Pin vin = getPin("V+");
        vin.addType("VCC");
        vin.addType("OUTPUT");

        addPin("V-", 0f, 0,5);
        Pin vout = getPin("V-");
        vout.addType("GND");

    }

}
