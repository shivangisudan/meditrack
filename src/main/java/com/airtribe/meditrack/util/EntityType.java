package com.airtribe.meditrack.util;

/** Entity kinds that need generated ids, with the prefix used for each. */
public enum EntityType {

    /** Doctor ids, prefixed DOC. */
    DOCTOR("DOC"),
    /** Patient ids, prefixed PAT. */
    PATIENT("PAT"),
    /** Appointment ids, prefixed APT. */
    APPOINTMENT("APT"),
    /** Bill ids, prefixed BILL. */
    BILL("BILL");

    private final String prefix;

    EntityType(String prefix) {
        this.prefix = prefix;
    }

    /** @return the prefix used in front of the number */
    public String getPrefix() {
        return prefix;
    }
}
