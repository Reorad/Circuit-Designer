package logic;

import java.util.HashSet;
import java.util.Set;

public class Pin {
    private final String name;
    private final Component owner;
    private final float maxVoltage;
    private final Set<String> types = new HashSet<>();

    private final int row;
    private final int col;

    public Pin(String name, float maxVoltage, Component owner, int row, int col) {
        this.name = name;
        this.maxVoltage = maxVoltage;
        this.owner = owner;
        this.row = row;
        this.col = col;
    }

    public void addType(String type) {
        this.types.add(type);
    }

    public void printTypes(){
        System.out.print(name + " : ");
        for (String type : this.types){
            System.out.print(type + " ");
        }
        System.out.println();
    }

    //Check if a PIN supports a type (GPIO22, PWM, SDA)
    public boolean supports(String type) { return this.types.contains(type); }

    public String getName() { return this.name; }
    public Component getOwner() { return this.owner; }
    public float getMaxVoltage() { return this.maxVoltage; }

    public int getRow() { return this.row; }
    public int getCol() { return this.col; }

}