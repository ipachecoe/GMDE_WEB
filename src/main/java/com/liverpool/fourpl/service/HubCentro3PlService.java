package com.liverpool.fourpl.service;

import com.liverpool.fourpl.beans.HubCentro3PL;
import com.liverpool.fourpl.beans.ResponseJSon;

public interface HubCentro3PlService {

    public ResponseJSon addHubCentro3pl(HubCentro3PL hubCentro3PL, String token);
    public ResponseJSon deleteHubCentro3pl(HubCentro3PL hubCentro3PL, String token);
    
    public ResponseJSon addHubCentro3plFlash(HubCentro3PL hubCentro3PL, String token);
    public ResponseJSon deleteHubCentro3plFlash(HubCentro3PL hubCentro3PL, String token);
    
}
