package logic;

public class ConnectionValidator {

    public static boolean canConnect(Pin a, Pin b) {
        if (either(a, b, "VCC", "GND")) return false;
        if (either(a, b, "SDA", "SCL")) return false;
        if (either(a, b, "VCC", "GPIO")) return false;
        if (tooMuchVoltage(a, b)) return false;
        return true;
    }

    private static boolean either(Pin a, Pin b, String x, String y) {
        return (a.supports(x) && b.supports(y))  || (a.supports(y) && b.supports(x));
    }

    // p1 --> p2 : p1 gives the voltage (OUTPUT, like ECHO or V+), p2 must be able to take it
    // PerfBoard checks every pair in both directions, so one direction is enough here
    private static boolean tooMuchVoltage(Pin p1, Pin p2) {
        return p1.supports("OUTPUT") && p1.getMaxVoltage() > p2.getMaxVoltage();
    }
}