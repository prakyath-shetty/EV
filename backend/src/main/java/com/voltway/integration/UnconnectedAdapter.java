package com.voltway.integration;
import com.voltway.station.IntegrationProfile;
/** Safe default: confirms profile presence without opening network or hardware connections. */
public final class UnconnectedAdapter implements IntegrationAdapter {
    private final String type; public UnconnectedAdapter(String type){this.type=type;}
    public String type(){return type;}
    public AdapterStatus validateConfiguration(IntegrationProfile profile){return new AdapterStatus(profile.isEnabled(),false,"Profile saved. External connection has not been attempted or verified.");}
}
