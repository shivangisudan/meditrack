package com.airtribe.meditrack.util;

/** Entity kinds that need generated ids, with the prefix used for each. */
public enum EntityType {

    DOCTOR("DOC"),
    PATIENT("PAT"),
    APPOINTMENT("APT"),
    BILL("BILL");

    private final String prefix;

    EntityType(String prefix) {
        this.prefix = prefix;
    }

    public String getPrefix() {
        return prefix;
    }
}
