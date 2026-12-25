import java.util.Set;

public class Pin {
    private final String name;
    private final Component owner;
    private final Set<PinType> types;

    public Pin(String name, Component owner, Set<PinType> types) {
        this.name = name;
        this.owner = owner;
        this.types = types;
    }

    public String getName() { return name; }
    public Component getOwner() { return owner; }
    public boolean supports(PinType type) { return types.contains(type); }
}