import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public abstract class  Component {

    private  String name;
    private final List<Pin> pins = new ArrayList<>();


    protected Component(String name){this.name=name;}

    public void addPin(String pinName, PinType ... types){
        pins.add(new Pin(pinName, this, Set.of(types)));
    }

    public Pin getPin(String pinName) {
        for (Pin pin : pins) {
            if (pin.getName().equals(pinName)) {
                return pin;
            }
        }
        throw new IllegalArgumentException("Invalid Pin");
    }

}
