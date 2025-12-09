package com.liverpool.fourpl.service;

import java.util.List;

import com.liverpool.fourpl.beans.Hub;
import com.liverpool.fourpl.beans.HubCentro3PL;
import com.liverpool.fourpl.beans.ResponseJSon;

public interface HubService {
    public ResponseJSon requestHub(Hub hub,String endPoint, String authHeader);
    public ResponseJSon requestHubCentro3pl(HubCentro3PL hubCentro3PL,String endPoint, String authHeader);
    public List<Hub> getHubAll(Hub hub,String endPoint, String authHeader);
    public List<Hub> getHub(Hub hub, String endPoint, String authHeader);
    public List<HubCentro3PL> getAllHubCentro3pl(HubCentro3PL hubCentro3PL,String endPoint, String authHeader);
   
}
