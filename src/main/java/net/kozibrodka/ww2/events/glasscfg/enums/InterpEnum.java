package net.kozibrodka.ww2.events.glasscfg.enums;

public enum InterpEnum {
    OLD_P2("Old Period:2"),
    OLD_P3("Old Period:3"),
    NEW_KK("INterp KK Period:2"),
    NEW_P3("New Period:3");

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