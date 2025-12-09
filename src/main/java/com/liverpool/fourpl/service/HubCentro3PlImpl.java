package com.liverpool.fourpl.service;

import com.liverpool.fourpl.action.BaseAction;
import com.liverpool.fourpl.beans.HubCentro3PL;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.util.Constantes;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class HubCentro3PlImpl extends BaseAction implements HubCentro3PlService {

    /**
     * 
     */
    private static final long serialVersionUID = 684291664831033200L;
    
    @Autowired
    public HubService hubService;

    @Override
    public ResponseJSon addHubCentro3pl(HubCentro3PL hubCentro3PL, String token) {
        return hubService.requestHubCentro3pl(hubCentro3PL,
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUBCENTRO + "/add", token);
    }

    @Override
    public ResponseJSon deleteHubCentro3pl(HubCentro3PL hubCentro3PL, String token) {

        return hubService.requestHubCentro3pl(hubCentro3PL,
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUBCENTRO + "/delete", token);
    }

    
    @Override
    public ResponseJSon addHubCentro3plFlash(HubCentro3PL hubCentro3PL, String token) {
        return hubService.requestHubCentro3pl(hubCentro3PL,
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUBCENTRO + "/addFlash", token);
    }

    @Override
    public ResponseJSon deleteHubCentro3plFlash(HubCentro3PL hubCentro3PL, String token) {

        return hubService.requestHubCentro3pl(hubCentro3PL,
                getStrEndPoint(Constantes.PARAMETER_ENDPOINT_HUB) + Constantes.ENDPOINT_HUBCENTRO + "/deleteFlash", token);
    }



}
