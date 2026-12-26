package net.kozibrodka.ww2.events.glasscfg.enums;

public enum InterpEnum {
    OLD_P2("Old Period:2"),
    HIGH_LATENCY("HIGH LATENCY"),
    STANDARD("INterp STANDARD Period:2 1,5 magic"),
    HIGH_LATENCY2("magic 1.0D");

    final String stringValue;

    InterpEnum() {
        this.stringValue = "Normal";
    }

    InterpEnum(String stringValue) {
        this.stringValue = stringValue;
    }

    @Override
    public String toString() {
        return stringValue;
    }
}