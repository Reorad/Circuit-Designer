package logic;

import com.sun.source.tree.ReturnTree;

public class ConnectionValidator {

    public static boolean canConnect(Pin a, Pin b) {
        if (either(a, b, "VCC", "GND")) return false;
        if (either(a, b, "SDA", "SCL")) return false;
        if (voltageSupported(a,b)) return false;
        return true;
    }

    private static boolean either(Pin a, Pin b, String x, String y) {
        return (a.supports(x) && b.supports(y))  || (a.supports(y) && b.supports(x));
    }

    private static boolean voltageSupported(Pin p1, Pin p2){
        // p1 --> p2 ( p1 is from ULTRASONIC so its OUTPUT pin ) P2 is GPIO pin
        // p1 is to p2 is from
        return (p1.supports("OUTPUT") || p2.supports("GPIO")
            && p1.getMaxVoltage() > p2.getMaxVoltage() );
    }
}