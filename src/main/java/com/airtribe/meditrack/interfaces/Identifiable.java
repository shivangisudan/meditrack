package com.airtribe.meditrack.interfaces;

/** Anything the clinic stores and looks up by a stable id. */
public interface Identifiable {

    /**
     * The stable identity of this object.
     *
     * @return the id
     */
    String getId();
}
