package ui;

import componenents.controlers.Esp32;
import componenents.senzors.Bmi160;
import componenents.senzors.HCSR04;
import componenents.sources.Battery;
import logic.Component;

import java.util.List;
import java.util.function.Function;

// One line in the parts menu. "create" builds a new component with the given name.
public record Part(String label, String prefix, Function<String, Component> create) {

    // Hardcoded for now, later this list comes from the database.
    public static List<Part> all() {
        return List.of(
                new Part("ESP32", "U", Esp32::new),
                new Part("BMI160", "S", Bmi160::new),
                new Part("HC-SR04", "S", HCSR04::new),
                new Part("Battery", "B", Battery::new)
        );
    }
}
