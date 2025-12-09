package com.liverpool.fourpl.service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import javax.json.Json;
import javax.json.JsonArray;
import javax.json.JsonObject;
import javax.json.JsonReader;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.CapacidadGeoApartado;
import com.liverpool.fourpl.beans.ConciliacionFile;
import com.liverpool.fourpl.beans.GuiaEstatus;
import com.liverpool.fourpl.beans.GuiaRequest;
import com.liverpool.fourpl.beans.GuiaResponse;
import com.liverpool.fourpl.beans.Rechazadas;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans.Respuesta3PL;
import com.liverpool.fourpl.beans.TipoEstatusGuia;
import com.liverpool.fourpl.beans.UsuarioEstatus;
import com.liverpool.fourpl.beans.guia.AcuseFolio;
import com.liverpool.fourpl.beans.guia.Articulos;
import com.liverpool.fourpl.beans.guia.Auth;
import com.liverpool.fourpl.beans.guia.EstatusPush;
import com.liverpool.fourpl.beans.guia.SolicitudGuia;
import com.liverpool.fourpl.contraguia.ObtieneSku;
import com.liverpool.fourpl.contraguia.Res;
import com.liverpool.fourpl.dao.UploadFileDao;
import com.liverpool.fourpl.helpers.json.service.JsonHelper;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

@Service
public class GuiaServiceImpl implements GuiaService {
	
	@Autowired
	UploadFileDao uploadDao;

    @Override
    public Respuesta3PL requestGuia(SolicitudGuia sol, String endPoint, String authHeader) {
        Respuesta3PL res = new Respuesta3PL();
        Auth auth = new Auth();
        auth.setToken(authHeader);
        sol.setAuth(auth);

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));

        HttpEntity<SolicitudGuia> entity = new HttpEntity<>(sol, headers);
        try {
            ResponseEntity<?> result = restTemplate.exchange(endPoint, HttpMethod.POST ,entity , Respuesta3PL.class);
            res = (Respuesta3PL) result.getBody();
        }catch(Exception ex) {
            ex.printStackTrace();
            res = null;
        }
        return res;
    }

    @Override
    public ResponseJSon buscaGuias(GuiaRequest guia, String authHeader, String endPoint) {
        ResponseJSon res = new ResponseJSon();

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));

        HttpEntity<GuiaRequest> entity = new HttpEntity<>(guia, headers);
        try {
            ResponseEntity<?> result = restTemplate.exchange(endPoint, HttpMethod.POST ,entity , ResponseJSon.class);
            res = (ResponseJSon) result.getBody();
        }catch(Exception ex) {
            ex.printStackTrace();
            res = new ResponseJSon();
            res.setCode(Constantes.RESPONSE_ERR);
            res.setMessage(Constantes.MSG_TIMEOUT);
        }
        return res;
    }
    @Override
    public ResponseJSon buscaIdUnico(GuiaRequest listaGuias, String authHeader, String endPoint) {
            ResponseJSon res = new ResponseJSon();

            RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", authHeader);
            headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
            
            HttpEntity<GuiaRequest> entity = new HttpEntity<>(listaGuias, headers);
            try {
                ResponseEntity<?> result = restTemplate.exchange(endPoint, HttpMethod.POST ,entity , ResponseJSon.class);
                res = (ResponseJSon) result.getBody();
            }catch(Exception ex) {
                ex.printStackTrace();
                res = new ResponseJSon();
                res.setCode(Constantes.RESPONSE_ERR);
                res.setMessage(Constantes.MSG_TIMEOUT);
            }
            return res;
        }
    
    

    @Override
    public ResponseJSon buscaListaGuias(List<GuiaRequest> listaGuias, String authHeader, String endPoint) {
        ResponseJSon res = new ResponseJSon();

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));

        HttpEntity<List<GuiaRequest>> entity = new HttpEntity<>(listaGuias, headers);
        try {
            ResponseEntity<?> result = restTemplate.exchange(endPoint, HttpMethod.POST ,entity , ResponseJSon.class);
            res = (ResponseJSon) result.getBody();
        }catch(Exception ex) {
            ex.printStackTrace();
            res = new ResponseJSon();
            res.setCode(Constantes.RESPONSE_ERR);
            res.setMessage(Constantes.MSG_TIMEOUT);
        }
        return res;
    }

    /*------------------------Rechazadas-------------------------------*/
    public ResponseJSon requesRechazadas(Rechazadas rechazadas,  String endPoint, String authHeader ) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new  HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", authHeader);
        HttpEntity<Rechazadas> entityCenter = new HttpEntity<>(rechazadas,headers);
        ResponseJSon responseJSon = null;
        try {
            responseJSon = restTemplate.postForObject(endPoint, entityCenter, ResponseJSon.class);
        }catch(Exception ex) {
            ex.printStackTrace();
            responseJSon = new ResponseJSon();
            responseJSon.setCode(Constantes.RESPONSE_ERR);
            responseJSon.setMessage(Constantes.MSG_TIMEOUT);
        }
        return responseJSon;

    }

    List<Rechazadas> listRechazadas;
    List<Rechazadas> recha;
    @Override
    public List<Rechazadas> rechazadasGetAll(Rechazadas rechazadas, String endPoint , String getGuiasRechazadas, String  authHeader) {
        listRechazadas = new ArrayList<Rechazadas>();
        recha = new ArrayList<Rechazadas>();
        try {
            ResponseJSon responseJSonRecha = requesRechazadas(rechazadas, endPoint + Constantes.ENDPOINT_CONSULTA_GUIA+ getGuiasRechazadas, authHeader);

            if (responseJSonRecha.getCode().compareTo("OK") == 0) {
                Gson gson = new Gson();
                String jsonStr = new String();
                ObjectMapper Obj = new ObjectMapper();
                try {
                    jsonStr = Obj.writeValueAsString(responseJSonRecha.getData());
                    Type listType = new TypeToken<ArrayList<Rechazadas>>() {
                    }.getType();
                    listRechazadas = gson.fromJson(jsonStr, listType);

                    for (Rechazadas listaRechazada : listRechazadas) {
                        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
                        try {
                            Date d = new Date(listaRechazada.getLrechazadasTS());
                            listaRechazada.setRechazadasTS(dateFormat.format(d));
                        }catch(Exception ex) {
                            ex.getMessage();
                        }
                        recha.add(listaRechazada);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return recha;
    }

    @Override
    public ResponseJSon requestGuiaEstatus(GuiaEstatus guiaEstatus, String endPoint, String authHeader) {
        ResponseJSon res = new ResponseJSon();

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));

        HttpEntity<GuiaEstatus> entity = new HttpEntity<>(guiaEstatus, headers);

        try {
            ResponseEntity<?> result = restTemplate.exchange(endPoint, HttpMethod.POST ,entity , ResponseJSon.class);
            //
            res = (ResponseJSon) result.getBody();
        }catch(Exception ex) {
            ex.printStackTrace();
            res = new ResponseJSon();
            res.setCode(Constantes.RESPONSE_ERR);
            res.setMessage(Constantes.MSG_TIMEOUT);
        }
        return res;
    }
    
    @Override
    public ResponseJSon requestCancelarGuia(GuiaRequest guia, String endPoint, String authHeader) {
        ResponseJSon res = new ResponseJSon();

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

        HttpEntity<GuiaRequest> entity = new HttpEntity<>(guia, headers);

        try {
            ResponseEntity<ResponseJSon> response = restTemplate.exchange(
                    endPoint,
                    HttpMethod.POST,
                    entity,
                    ResponseJSon.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return response.getBody();
            }

            res.setCode(Constantes.RESPONSE_ERR);
            res.setMessage("El backend respondió con estado: " + response.getStatusCodeValue());
            return res;

        } catch (Exception ex) {
            ex.printStackTrace();

            res.setCode(Constantes.RESPONSE_ERR);
            res.setMessage(Constantes.MSG_TIMEOUT);
            return res;
        }
    }



    @Override
    public ResponseJSon requestAcuses(AcuseFolio af, String authHeader, String endPoint) {
        ResponseJSon res = new ResponseJSon();

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));

        HttpEntity<AcuseFolio> entity = new HttpEntity<>(af, headers);
        try {
            ResponseEntity<?> result = restTemplate.exchange(endPoint, HttpMethod.POST ,entity , ResponseJSon.class);
            res = (ResponseJSon) result.getBody();
        }catch(Exception ex) {
            ex.printStackTrace();
            res = new ResponseJSon();
            res.setCode(Constantes.RESPONSE_ERR);
            res.setMessage(Constantes.MSG_TIMEOUT);
        }
        return res;
    }

    @Override
    public AcuseFolio getEstatusAcuse(AcuseFolio af, String authHeader, String endPoint) {
        Gson gson = new Gson();
        String jsonStr = new String();
        ObjectMapper Obj = new ObjectMapper();
        AcuseFolio naf = new AcuseFolio();
        ResponseJSon responseObj = requestAcuses(af, authHeader, endPoint);
        if(responseObj.getCode().equals("ERR")) {
            return null;
        }else {
            Object obj = (Object) responseObj.getData();
            try {
                jsonStr = Obj.writeValueAsString(obj);
                naf = gson.fromJson(jsonStr, AcuseFolio.class);
            }catch(Exception ex) {}
        }
        return naf;
    }

    @Override
    public AcuseFolio existeFolioGuia(AcuseFolio af, String authHeader, String endPoint) {
        Gson gson = new Gson();
        String jsonStr = new String();
        ObjectMapper Obj = new ObjectMapper();
        AcuseFolio naf = null;
        ResponseJSon responseObj = requestAcuses(af, authHeader, endPoint);
        if(responseObj.getCode().equals("ERR")) {
            return naf;
        }else {
            Object obj = (Object) responseObj.getData();
            try {
                jsonStr = Obj.writeValueAsString(obj);
                naf = gson.fromJson(jsonStr, AcuseFolio.class);
            }catch(Exception ex) {}
        }
        return naf;
    }

    @Override
    public boolean updateEstatusAcuse(AcuseFolio af, String authHeader, String endPoint) {
        boolean res = false;
        ResponseJSon responseObj = requestAcuses(af, authHeader, endPoint);
        if(responseObj.getCode().equals("ERR")) {
            res = false;
        }else {
            res = true;
        }
        return res;
    }

    @Override
    public boolean addGuiaFolio(AcuseFolio af, String authHeader, String endPoint) {
        boolean res = false;
        try {
            ResponseJSon responseObj = requestAcuses(af, authHeader, endPoint);
            if(responseObj.getCode().equals("ERR")) {
                return res;
            }else {
                res = true;
            }
        } catch (Exception e) {
            e.getMessage();
        }
        return res;
    }

    @Override
    public List<AcuseFolio> listaFoliosGen(AcuseFolio af, String authHeader, String endPoint) {
        List<AcuseFolio> lsta = new ArrayList<AcuseFolio>();
        try {
            ResponseJSon responseJSon = requestAcuses(af, authHeader, endPoint);
            if (responseJSon.getCode().compareTo("OK") == 0) {
                Gson gson = new Gson();
                String jsonStr = new String();
                ObjectMapper Obj = new ObjectMapper();
                try {
                    jsonStr = Obj.writeValueAsString(responseJSon.getData());
                    Type listType = new TypeToken<ArrayList<AcuseFolio>>() {}.getType();
                    lsta = gson.fromJson(jsonStr, listType);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.getMessage();
        }
        return lsta;
    }

    @Override
    public List<GuiaResponse> listaGuiaResponse(AcuseFolio af, String authHeader, String endPoint) {
        List<GuiaResponse> lstg = new ArrayList<GuiaResponse>();
        try {
            ResponseJSon responseJSon = requestAcuses(af, authHeader, endPoint);
            if (responseJSon.getCode().compareTo("OK") == 0) {
                Gson gson = new Gson();
                String jsonStr = new String();
                ObjectMapper Obj = new ObjectMapper();
                try {
                    jsonStr = Obj.writeValueAsString(responseJSon.getData());
                    Type listType = new TypeToken<ArrayList<GuiaResponse>>() {}.getType();
                    lstg = gson.fromJson(jsonStr, listType);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.getMessage();
        }
        return lstg;
    }

    @Override
    public Res buscaSKU(ObtieneSku osku, String endPoint) {
        Res res = new Res();

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));

        HttpEntity<ObtieneSku> entity = new HttpEntity<>(osku, headers);
        ResponseEntity<?> result = restTemplate.exchange(endPoint, HttpMethod.POST ,entity , String.class);

        String jsonStr = new String();
        ObjectMapper Obj = new ObjectMapper();
        try {
            jsonStr = Obj.writeValueAsString(result.getBody());
        } catch (JsonProcessingException e) {	
            e.printStackTrace();
        }

        res = this.parseContraguiaResponse(jsonStr);
        return res;
    }

    private Res parseContraguiaResponse(String json) {
        Res res = new Res();
        String mensajetodo = null;
        try {
            String limpioJson = json.replace("\\", "");
            limpioJson = limpioJson.substring(1, limpioJson.length()-1);
            InputStream is = new ByteArrayInputStream(limpioJson.getBytes());
            JsonReader reader = Json.createReader(is);
            JsonObject baseO = reader.readObject();
            reader.close();
            JsonObject resO = baseO.getJsonObject("res");
            
            long centroIdnum =resO.getInt("centroId");
            res.setCentroId(centroIdnum);
            mensajetodo = resO.getString("msj");
            
            if(res!=null && res.getCentroId()!=01){
            	  long centroId = resO.getInt("centroId");
                  res.setCentroId(centroId);                 
                  long consecutivo = 0;
                  try {
                      String cons = resO.getString("consecutivo");
                      consecutivo = Integer.valueOf(cons);
                  }catch(Exception ex) {}
                  res.setConsecutivo(consecutivo);

                  res.setTotal_guias(resO.getString("total_guias"));

                  JsonArray ja = resO.getJsonArray("sku");
                  List<Articulos> lst = new ArrayList<Articulos>();
                  for(int i=0; i<ja.size(); i++) {
                      Articulos art = new Articulos();
                      JsonObject jo = ja.getJsonObject(i);
                      art.setUnidad_medida_peso(jo.getString("unidad_medida_peso"));
                      art.setPeso(jo.getString("peso"));
                      art.setUnidad_medida_dimension(jo.getString("unidad_medida_dimension"));
                      art.setLargo(jo.getString("largo"));
                      art.setAncho(jo.getString("ancho"));
                      art.setAlto(jo.getString("alto"));
                      art.setPrecio(jo.getString("precio"));
                      art.setLp(jo.getString("sku"));
                      lst.add(art);
                  }
                  res.setLstart(lst);
				
			} else {
				 centroIdnum = resO.getInt("centroId");
				 if (centroIdnum >=0) {
		            res.setCentroId(centroIdnum);
				 }
				 String tipoMensaje= resO.getString("tipomensaje");    
				 if (tipoMensaje !=null) {
	                 res.setTipomensaje(tipoMensaje);
					 	}
                 
                 String  msj = resO.getString("msj");
                 if (msj !=null) {
                     	res.setMsj(msj);
					 	}
			}

        }catch(Exception ex) {
            ex.printStackTrace();
            if (mensajetodo !=null) {
                	res.setMsj(mensajetodo);
			}
            
        }
        return res;
    }

    @Override
    public void requestUpdateEstatus(SolicitudGuia sol, String authHeader, String endPoint) {
        Auth auth = new Auth();
        auth.setToken(authHeader);
        sol.setAuth(auth);

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));

        HttpEntity<SolicitudGuia> entity = new HttpEntity<>(sol, headers);
        try {
            restTemplate.exchange(endPoint, HttpMethod.POST ,entity , ResponseJSon.class);
        }catch(Exception ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public Respuesta3PL requestPushEstatus(EstatusPush sol, String authHeader, String endPoint) {
        Auth auth = new Auth();
        auth.setToken(authHeader);
        Respuesta3PL res = new Respuesta3PL();

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));

        HttpEntity<EstatusPush> entity = new HttpEntity<>(sol, headers);
        try {
            ResponseEntity<?> result = restTemplate.exchange(endPoint, HttpMethod.POST ,entity , Respuesta3PL.class);
            res = (Respuesta3PL) result.getBody();
        }catch(Exception ex) {
            ex.printStackTrace();
            res= null;
        }

        return res;
    }

    /**
     * Metodo que busca la lista de estatus de las guias {LIPR, 'VMEN', 'NMEN', 'ETOT', 'RALM}, con esta lista llenamos
     * el combo de estatus de la tabla de consukta de guias.
     *
     * @param endPoint
     * @param authHeader
     * @return listaTipoEstatusGuia Lista con los estatus en el que se encuentran las guias.
     **/
    @Override
    public List<TipoEstatusGuia> requestListaTipoEstatus(String endPoint, String authHeader) {
        List<TipoEstatusGuia> listaTipoEstatusGuia = new ArrayList<TipoEstatusGuia>();
        ResponseJSon responseJsonEstatus = requestGuiaEstatusAll(null, endPoint + Constantes.ENDPOINT_USU + "/getEstatusGuia", authHeader);
        //ResponseJSon responseJsonEstatus = requestGuiaEstatusAll(null, "http://localhost:8080/UsuarioApi/4pl/user/getEstatusGuia", authHeader);
        if (responseJsonEstatus.getCode().compareTo("OK") == 0) {
            Gson gson = new Gson();
            String jsonStr = new String();
            ObjectMapper Obj = new ObjectMapper();
            try {
                jsonStr = Obj.writeValueAsString(responseJsonEstatus.getData());
                Type listType = new TypeToken<ArrayList<UsuarioEstatus>>() {}
                        .getType();
                listaTipoEstatusGuia = gson.fromJson(jsonStr, listType);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return listaTipoEstatusGuia;
    }

    /**
     * Metodo que realiza la llamada al servicio que provee la lista de los estatus de guias.
     *
     * @param endPoint
     * @param authHeader
     * @return responseEstatus del servicio que provee la lista de los estatus que puede tener una guia.
     **/
    public ResponseJSon requestGuiaEstatusAll(TipoEstatusGuia estatusList, String endPoint, String authHeader) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", authHeader);
        HttpEntity<TipoEstatusGuia> entityStatus = new HttpEntity<TipoEstatusGuia>(estatusList, headers);
        ResponseJSon responseEstatus = null;
        try {
            responseEstatus = restTemplate.postForObject(endPoint, entityStatus, ResponseJSon.class);
        } catch(Exception ex) {
            ex.printStackTrace();
            responseEstatus = new ResponseJSon();
            responseEstatus.setCode(Constantes.RESPONSE_ERR);
            responseEstatus.setMessage(Constantes.MSG_TIMEOUT);
        }
        return responseEstatus;
    }

    @Override
    public String getEstatus3pl(GuiaEstatus guiaEstatus, String endPoint, String authHeader) {
        String jsonStr = new String();
        ResponseJSon responseJsonEstatus = getEstatus3plService(guiaEstatus, endPoint + "/getEstatus4pl", authHeader);
        //ResponseJSon responseJsonEstatus = getEstatus3plService(guiaEstatus, "http://localhost:8080/EstatusApi/4pl/estatus/getEstatus4pl", authHeader);
        if (responseJsonEstatus.getCode().compareTo("OK") == 0) {
            try {
                jsonStr = responseJsonEstatus.getData().toString();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return jsonStr;
    }

    /**
     * Metodo que realiza la llamada al servicio que provee la lista de modificaciones que ha sufrido un usuario en el tiempo.
     *
     * @param endPoint
     * @param authHeader
     * @return responseEstatus del servicio que provee la lista de los estatus que puede tenr un usuario.
     **/
    public ResponseJSon getEstatus3plService(GuiaEstatus guiaEstatus, String endPoint, String authHeader) {
        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization", authHeader);
        HttpEntity<GuiaEstatus> entityStatus = new HttpEntity<>(guiaEstatus, headers);
        ResponseJSon responseEstatus = null;
        try {
            responseEstatus = restTemplate.postForObject(endPoint, entityStatus, ResponseJSon.class);
        } catch(Exception ex) {
            ex.printStackTrace();
            responseEstatus = new ResponseJSon();
            responseEstatus.setCode(Constantes.RESPONSE_ERR);
            responseEstatus.setMessage(Constantes.MSG_TIMEOUT);
        }
        return responseEstatus;
    }
    
    @Override
    public List<ConciliacionFile> getEstatusConciliacionFile(String endPoint, String authHeader) {

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization" , authHeader);

        try {
            HttpEntity<?> entity = new HttpEntity<>(headers);
            ResponseEntity<ResponseJSon> result = restTemplate.exchange(endPoint, HttpMethod.GET , entity, ResponseJSon.class);

            String jsonStr = new String();
            ObjectMapper Obj = new ObjectMapper();

            ResponseJSon res = result.getBody();

            if(HttpStatus.OK != result.getStatusCode() || !HttpStatus.OK.getReasonPhrase().equals(res.getCode())) {
                return null;
            }

            jsonStr = Obj.writeValueAsString(res.getData());
            Type listType = new TypeToken<ArrayList<ConciliacionFile>>(){}.getType();
            List<ConciliacionFile> cfs = JsonHelper.fromJson(jsonStr, listType);
            return cfs;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public InputStream getDownloadConciliacionFile(String endPoint, String authHeader, String fileName) {

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_OCTET_STREAM));
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization" , authHeader);

        ConciliacionFile cf = new ConciliacionFile();
        cf.setFileName(fileName);

        try {
            HttpEntity<ConciliacionFile> entity = new HttpEntity<>(cf, headers);
            ResponseEntity<Resource> result = restTemplate.exchange(endPoint, HttpMethod.POST , entity, Resource.class);

            if(HttpStatus.OK != result.getStatusCode()) {
                return null;
            }

            return result.getBody().getInputStream();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Boolean getDeleteConciliacionFile(String endPoint, String authHeader, String fileName) {

        RestTemplate restTemplate = new RestTemplate(Utils.getClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.set("Authorization" , authHeader);

        ConciliacionFile cf = new ConciliacionFile();
        cf.setFileName(fileName);

        try {
            HttpEntity<ConciliacionFile> entity = new HttpEntity<>(cf, headers);
            ResponseEntity<ResponseJSon> result = restTemplate.exchange(endPoint, HttpMethod.DELETE , entity, ResponseJSon.class);

            ResponseJSon res = result.getBody();

            if(HttpStatus.OK == result.getStatusCode() && HttpStatus.OK.getReasonPhrase().equals(res.getCode())) {
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public List<CapacidadGeoApartado> getApartadoID(String apartadoId) {
		return uploadDao.buscaPorApartadoID(apartadoId);
	}
}