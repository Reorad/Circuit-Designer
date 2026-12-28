package logic;

import java.util.ArrayList;
import java.util.List;


public abstract class  Component {

    private  String name;
    private final List<Pin> pins = new ArrayList<>();
    private float price;


    protected Component(String name, float price) {
        this.name=name;
        this.price=price;
    }

    protected void addPin(String pinName, float maxVoltage) {
        Pin pin = new Pin(pinName, maxVoltage, this);
        pins.add(pin);
    }

    public void PrintPinTypes(){
        System.out.println("Component " + this.name);
        for (Pin pin : pins){
            pin.printTypes();
        }
    }

    public Pin getPin(String pinName) {
        for (Pin pin : pins) {
            if (pin.getName().equals(pinName)) {
                return pin;
            }
        }
        throw new IllegalArgumentException("Invalid Pin");
    }

    public float getPrice() {
        return price;
    }
}
