package net.kozibrodka.ww2.events.glasscfg.enums;

public enum InterpEnum {
    STANDARD("STANDARD 1.5D magic"),
    HIGH_LATENCY("HIGH LATENCY");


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