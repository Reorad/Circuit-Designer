package logic;

public class ConnectionValidator {

    public static boolean canConnect(Pin a, Pin b) {
        if (either(a, b, "VCC", "GND")) return false;
        if (either(a, b, "SDA", "SCL")) return false;
        return true;
    }

    private static boolean either(Pin a, Pin b, String x, String y) {
        return (a.supports(x) && b.supports(y))
                || (a.supports(y) && b.supports(x));
    }
}