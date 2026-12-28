package logic;

import java.util.HashSet;
import java.util.Set;

public class Pin {
    private final String name;
    private final Component owner;
    private final float maxVoltage;
    private final Set<String> types = new HashSet<>();

    public Pin(String name, float maxVoltage, Component owner) {
        this.name = name;
        this.maxVoltage = maxVoltage;
        this.owner = owner;
    }

    public void addType(String type) {
        types.add(type);
    }

    public String getName() { return name; }
    public Component getOwner() { return owner; }
    public float getMaxVoltage() { return maxVoltage; }
    public boolean supports(String type) { return types.contains(type); }
}