package componenents.senzors;

import logic.Component;
import logic.Pin;

public class HCSR04 extends Component {

    public HCSR04(String name) {
        super(name,35.0f,4,2);

        addPin("VIN",5.0f,0,0);
        Pin VIN = getPin("VIN");
        VIN.addType("VCC");

        addPin("TRIG",5.0f,0,1);
        Pin TRIG = getPin("TRIG");
        TRIG.addType("INPUT");

        addPin("ECHO",5.0f,0,2);
        Pin ECHO = getPin("ECHO");
        ECHO.addType("OUTPUT");

        addPin("GND",0f,0,3);
        Pin GND = getPin("GND");
        GND.addType("GND");


    }

}
