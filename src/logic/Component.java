package logic;

import java.util.ArrayList;
import java.util.List;


public abstract class  Component {

    private  String name;
    private final List<Pin> pins = new ArrayList<>();
    private float price;

    private final int width;
    private final int height;

    protected Component(String name, float price, int width, int height) {
        this.name=name;
        this.price=price;
        this.width=width;
        this.height=height;
    }

    protected void addPin(String pinName, float maxVoltage, int row, int col) {
        Pin pin = new Pin(pinName, maxVoltage, this, row, col);
        pins.add(pin);
    }
    public void PrintPinTypes(){
        System.out.println("Component " + this.name);
        for (Pin pin : pins){
            pin.printTypes();
        }
    }

    //Getter functions
    public List<Pin> getListPins(){ return List.copyOf(pins); }
    public Pin getPin(String pinName) {
        for (Pin pin : pins) {
            if (pin.getName().equals(pinName)) {
                return pin;
            }
        }
        throw new IllegalArgumentException("Invalid Pin");
    }

    public String getName() { return name; }
    public float getPrice() {
        return price;
    }
    public int getWidth() {return width; }
    public int getHeight() {return height; }
}
