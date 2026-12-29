package com.voltway.integration;
import com.voltway.station.IntegrationProfile;
/** Software boundary only. Adapters must never connect to a device without explicit operator setup. */
public interface IntegrationAdapter {
    String type();
    AdapterStatus validateConfiguration(IntegrationProfile profile);
    record AdapterStatus(boolean configured, boolean connected, String message) {}
}
