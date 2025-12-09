package com.liverpool.fourpl.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.net.ssl.SSLContext;
import javax.print.Doc;
import javax.print.DocFlavor;
import javax.print.DocPrintJob;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.print.SimpleDoc;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.servlet.http.HttpServletRequest;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.apache.commons.codec.binary.Base64;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.TrustStrategy;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.liverpool.fourpl.beans.Bitacora;
import com.liverpool.fourpl.beans.Center;
import com.liverpool.fourpl.beans.Privilegios;
import com.liverpool.fourpl.beans.guia.Articulos;
import com.liverpool.fourpl.beans.guia.Destinatario;


public class Utils {

	public static String FORMATO_FECHA_1 = "yyyy-MM-dd";
	public static String FORMATO_FECHA_2 = "yyyyMMdd";
	public static String FORMATO_FECHA_HR_1 = "yyyy-MM-dd HH:mm:ss";
	public static String FORMATO_FECHA_HR_2 = "ddMMyyHHmmssSSS";
	private static final String RESERVADAS[] = { "<", ">", "&lt;", "&gt;", "SELECT", "/*", "*/", "*", "FROM", "--",
			"WHERE" };

	public static String formatDate(java.util.Date utilDate) {
		if (utilDate != null) {
			SimpleDateFormat sdf = new SimpleDateFormat(FORMATO_FECHA_1);
			return sdf.format(utilDate);
		} else {
			return null;
		}
	}
	
	public static String formatDate2(java.util.Date utilDate) {
		if (utilDate != null) {
			SimpleDateFormat sdf = new SimpleDateFormat(FORMATO_FECHA_2);
			return sdf.format(utilDate);
		} else {
			return null;
		}
	}

	public static String formatDate1(java.util.Date utilDate) {
		if (utilDate != null) {
			SimpleDateFormat sdf = new SimpleDateFormat(FORMATO_FECHA_HR_1);
			return sdf.format(utilDate);
		} else {
			return null;
		}
	}
	
	public static String formatDatePeticionGuia (java.util.Date utilDate) {
		if (utilDate != null) {
			SimpleDateFormat sdf = new SimpleDateFormat(FORMATO_FECHA_HR_2);
			return sdf.format(utilDate);
		} else {
			return null;
		}
	}

	// Convierte ASCII a Hex
	public static String asciiToHex(String ascii) {
		char[] chars = ascii.toCharArray();
		StringBuffer hex = new StringBuffer();
		for (int i = 0; i < chars.length; i++) {
			hex.append(Integer.toHexString((int) chars[i]));
		}
		return hex.toString();
	}

	// Convierte Hex a Ascii
	public static String hexToAscii(String hexStr) {
		StringBuilder output = new StringBuilder("");

		for (int i = 0; i < hexStr.length(); i += 2) {
			String str = hexStr.substring(i, i + 2);
			output.append((char) Integer.parseInt(str, 16));
		}
		return output.toString();
	}

	public static java.sql.Date parseSQLDate(java.util.Date utilDate) {
		if (utilDate != null)
			return new java.sql.Date(utilDate.getTime());
		else
			return null;
	}

	public static boolean enviarCorreo(String destinatario, String asunto, String cuerpo, String us, String pa) {
		boolean correcto = false;
		Properties props = System.getProperties();
		props.put("mail.smtp.host", "smtp.gmail.com");
		props.put("mail.smtp.user", us);
		props.put("mail.smtp.clave", pa);
		props.put("mail.smtp.auth", "true");
		props.put("mail.smtp.starttls.enable", "true");
		props.put("mail.smtp.port", "587");

		Session session = Session.getDefaultInstance(props);
		MimeMessage message = new MimeMessage(session);

		try {
			message.setFrom(new InternetAddress(us));
			message.addRecipients(Message.RecipientType.TO, destinatario);
			message.setSubject(asunto);
			message.setText(cuerpo);
			Transport transport = session.getTransport("smtp");
			transport.connect("smtp.gmail.com", us, pa);
			transport.sendMessage(message, message.getAllRecipients());
			transport.close();
			correcto = true;
		} catch (MessagingException me) {
			correcto = false;
			me.printStackTrace();
		}
		return correcto;
	}

	public static String rellenarCeros(String cadena, int noCeros) {
		if (cadena != null) {
			int len = cadena.length();
			if (noCeros > len) {
				for (int i = 0; i < (noCeros - len); i++) {
					cadena = '0' + cadena;
				}
			}
			return cadena;
		} else
			return "";

	}

	public static boolean noNuloObj(Object obj) {
		return obj != null ? true : false;
	}

	public static Object getNoNulo(Object obj) {
		return obj != null ? obj : "";
	}

	public static String getNoNulo(String obj) {
		return obj != null && !"".equals(obj.trim()) ? obj : "";
	}

	public static boolean noNulo(String obj) {
		return obj != null && !"".equals(obj.trim()) ? true : false;
	}

	public static java.util.Date ultimoDiaMes(int anio, int mes) {
		Calendar cal = new GregorianCalendar(anio, mes, 0);
		return cal.getTime();

	}

	public static java.util.Date primerDiaMes(int anio, int mes) {
		Calendar cal = new GregorianCalendar(anio, mes - 1, 1);
		return cal.getTime();

	}

	public static String getFechaFormato(java.util.Date fecha, String formato) {

		return new SimpleDateFormat(formato).format(fecha);
	}

	public static String getFechaFormato(String fecha, String formato, String formatoFin) throws Exception {
		SimpleDateFormat frmt = new SimpleDateFormat(formato);
		java.util.Date fechad = frmt.parse(fecha);
		String ffin = new SimpleDateFormat(formatoFin).format(fechad);

		String dia = ffin.substring(0, 3);
		String mes = getMesDesc(ffin.substring(3, 5));
		String anio = ffin.substring(5);

		ffin = dia + mes + anio;

		return ffin;
	}

	private static String getMesDesc(String mes) {
		String mesd = "";

		if ("01".equals(mes)) {
			mesd = "ENE";
		} else if ("02".equals(mes)) {
			mesd = "FEB";
		} else if ("03".equals(mes)) {
			mesd = "MAR";
		} else if ("04".equals(mes)) {
			mesd = "ABR";
		} else if ("05".equals(mes)) {
			mesd = "MAY";
		} else if ("06".equals(mes)) {
			mesd = "JUN";
		} else if ("07".equals(mes)) {
			mesd = "JUL";
		} else if ("08".equals(mes)) {
			mesd = "AGO";
		} else if ("09".equals(mes)) {
			mesd = "SEP";
		} else if ("10".equals(mes)) {
			mesd = "OCT";
		} else if ("11".equals(mes)) {
			mesd = "NOV";
		} else if ("12".equals(mes)) {
			mesd = "DIC";
		}

		return mesd;
	}

	public static String limpia(String str) {

		for (int i = 0; i < RESERVADAS.length; i++) {
			if (str.indexOf(RESERVADAS[i]) > -1) {
				str = "";
			}
		}

		return str;
	}

	public static byte[] zipCFDI(String nomxml, String nompdf, byte[] xml, byte[] pdf) throws Exception {
		byte[] zbais = null;

		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ZipOutputStream zos = new ZipOutputStream(baos);

		try {
			ZipEntry entry = new ZipEntry(nomxml);
			entry.setSize(xml.length);
			zos.putNextEntry(entry);
			zos.write(xml);
			zos.closeEntry();

			entry = new ZipEntry(nompdf);
			entry.setSize(pdf.length);
			zos.putNextEntry(entry);
			zos.write(pdf);
			zos.closeEntry();

			zos.close();
			zbais = baos.toByteArray();

		} catch (Exception e) {
			throw new Exception(e.getLocalizedMessage());
		}

		return zbais;
	}

	public static boolean esNumerico(String num) {
		try {
			Integer.parseInt(num);
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	public static boolean validaRFCPattern(String rfc) {
		rfc = rfc.toUpperCase().trim();
		// return
		// rfc.toUpperCase().matches("[A-Z�&]{3,4}[0-9]{2}[0-1][0-9][0-3][0-9][A-Z0-9][A-Z0-9][0-9A-Z]?");
		// //2char homoclave
		return rfc.toUpperCase().matches("[A-Z�&]{3,4}[0-9]{2}[0-1][0-9][0-3][0-9][A-Z0-9][A-Z0-9][0-9A-Z]"); // 3char
																												// homoclave
	}

	public static boolean validaCPPattern(String cp) {
		return cp.toUpperCase().matches("[0-9]{5}");
	}

	public static boolean validaGenPattern(String str, String tipo, int longitud) {
		boolean val = false;

		if (tipo.equals("N")) {
			val = str.toUpperCase().matches("[0-9]{" + longitud + "}");
		} else if (tipo.equals("AN")) {
			val = str.toUpperCase().matches("[A-Z0-9]{" + longitud + "}");
		} else if (tipo.equals("A")) {
			val = str.toUpperCase().matches("[A-Z]{" + longitud + "}");
		}

		return val;
	}

	public static String cryptWithMD5(String pass) {
		try {
			MessageDigest md = MessageDigest.getInstance("MD5");
			byte[] passBytes = pass.getBytes();
			md.reset();
			byte[] digested = md.digest(passBytes);
			StringBuffer sb = new StringBuffer();

			for (int i = 0; i < digested.length; i++) {
				sb.append(Integer.toHexString(0xff & digested[i]));
			}
			return sb.toString();
		} catch (NoSuchAlgorithmException ex) {
			Logger.getLogger(Utils.class.getName()).log(Level.SEVERE, null, ex);
		}
		return null;
	}
	public static <T> Object castJsonToObject(Object strJson, Class<T> classType) {
		Gson gson = new Gson();
		String jsonStr = new String();
		ObjectMapper Obj = new ObjectMapper();
		try {
			jsonStr = Obj.writeValueAsString(strJson);
			return gson.fromJson(jsonStr, classType);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
	}
	
	public static <T> T castJsonToObjectList(Object strJson, Type classType) {
		Gson gson = new Gson();
		String jsonStr = new String();
		ObjectMapper Obj = new ObjectMapper();
		try {
			jsonStr = Obj.writeValueAsString(strJson);
			return gson.fromJson(jsonStr, classType);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
	}
	
	public static Bitacora newBitacora( String iduser, String modulo, String detalle ) {
		Bitacora bitacora = new Bitacora();
		bitacora.setBitacoraIDCreacion(iduser);
		bitacora.setBitacoraFechaCreacion(new Timestamp(System.currentTimeMillis()));
		bitacora.setBitacoraModulo(modulo);
		bitacora.setBitacoraDetalle(detalle);
		return bitacora;
	}	
	
	public static void printEtiqueta (InputStream psStream){
		if (psStream == null) {
	    	return;
	    }
		DocFlavor psInFormat = DocFlavor.INPUT_STREAM.AUTOSENSE;
		Doc myDoc = new SimpleDoc(psStream, psInFormat, null);  
		PrintRequestAttributeSet aset = new HashPrintRequestAttributeSet();
		PrintService[] services = PrintServiceLookup.lookupPrintServices(psInFormat, aset);
		
		PrintService myPrinter = null;
		for (int i = 0; i < services.length; i++){
			String svcName = services[i].toString();           
			if (svcName.contains("PDF")){
				myPrinter = services[i];
				break;
			}
		}
		 
		if (myPrinter != null) {
		    DocPrintJob job = myPrinter.createPrintJob();
		    try {
		    	job.print(myDoc, aset);
		    } catch (Exception pe) {pe.printStackTrace();}
		} else {
		    System.out.println("no printer services found");
		}
	}
	
	public static boolean tienePrivilegio(List<Privilegios> lstp, Privilegios priv) {
		boolean pri= false;	 
		for (Privilegios privilegios : lstp) {
			if (privilegios.getFuncionModulo().equalsIgnoreCase(priv.getFuncionModulo()) &&
				 privilegios.getFuncionOper().equals(priv.getFuncionOper())&&
				 privilegios.getPerfilId().equals(priv.getPerfilId())) {				 
				 pri=true;	
				break;
			}
		}
		return pri ;
	}
	
	public static String getXMLTrazabilidad(String remision) {
		return "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:wbi=\"http://liverpool.com.mx/schemas/wbi\">" + 
				"<soapenv:Header/>" + 
				"<soapenv:Body>" + 
				"<wbi:SATSOM01>" + 
				"<wbi:orden>"+remision+"</wbi:orden>" + 
				"</wbi:SATSOM01>" + 
				"</soapenv:Body>" + 
				"</soapenv:Envelope>";
	}
	
	public static String getOVREMHRequest(String remision) {
		return "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:rem=\"http://www.liverpool.com.mx/AV/Remisiones_wbi/\">" + 
					"<soapenv:Header/>" + 
					"<soapenv:Body>" + 
						"<rem:ConsultaOVREMHRequest>" + 
							"<IndicadorConsulta>RM</IndicadorConsulta>" + 
							"<OrdenEntrega_Remision>"+rellenarCeros(remision, 11)+"</OrdenEntrega_Remision>" + 
						"</rem:ConsultaOVREMHRequest>" + 
					"</soapenv:Body>" + 
				"</soapenv:Envelope>";
	}
	
	public static String getOVREMDRequest(String remision) {
		return "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:rem=\"http://www.liverpool.com.mx/AV/Remisiones_wbi/\">" + 
					"<soapenv:Header/>" + 
					"<soapenv:Body>" + 
						"<rem:ConsultaOVREMDRequest>" + 
							"<IndicadorConsulta>RM</IndicadorConsulta>" + 
							"<OrdenEntrega_Remision>"+rellenarCeros(remision, 11)+"</OrdenEntrega_Remision>" + 
						"</rem:ConsultaOVREMDRequest>" + 
					"</soapenv:Body>" + 
				"</soapenv:Envelope>";
	}
	
	public static Destinatario obtieneDatosRemitente(String xml) {
		Destinatario des = new Destinatario();
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = null;
        DocumentBuilder builderInt = null;
        try {
        	builder = factory.newDocumentBuilder();
            InputSource is = new InputSource();
            is.setCharacterStream(new StringReader(xml));
            try {
	            Document doc = builder.parse(is);
	            //obtiene el xml 
	            String xmlInterno = doc.getElementsByTagName("liv:respuestaXML").item(0).getTextContent();
	            
	            //Se vuelve a interpretar el nuevo xml
	            builderInt = factory.newDocumentBuilder();
	            InputSource isInt = new InputSource();
	            isInt.setCharacterStream(new StringReader(xmlInterno));
	            Document docInt = builderInt.parse(isInt);
	            
	            //Obtiene datos para el remitente
	            String nom="", tel="", cp="";
	            NamedNodeMap atributos = docInt.getElementsByTagName("Res").item(0).getAttributes();
				for (int i = 0; i < atributos.getLength(); i++)
				{
				    Node currentItem = atributos.item(i);
				    if(currentItem.getNodeName().equals("no")) {
				    	nom = currentItem.getNodeValue();
				    }else if(currentItem.getNodeName().equals("t1")) {
				    	tel = currentItem.getNodeValue();
				    }else if(currentItem.getNodeName().equals("cp")) {
				    	cp = currentItem.getNodeValue();
				    }
				}
				des.setNombre_cliente(nom);
				des.setTel_cliente(tel);
				des.setCp_cliente(cp);
	            
	        } catch (SAXException e) {
	        	e.getMessage();
	        } catch (IOException e) {
	        	e.getMessage();
	        } catch (Exception ex) {
	        	ex.getMessage();
	        }
        } catch (ParserConfigurationException e1) {
        	e1.getMessage();
        }
		return des;
	}
	
	public static Destinatario obtieneDatosEMH(String xml) {
		Destinatario des = new Destinatario();
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = null;
        try {
        	builder = factory.newDocumentBuilder();
            InputSource is = new InputSource();
            is.setCharacterStream(new StringReader(xml));
            try {
	            Document doc = builder.parse(is);
	            String codigo = doc.getElementsByTagName("CodRespuesta").item(0).getTextContent();
	            
	            if(codigo.equals("000")) {
	            	//Obtiene datos para el remitente
		            String nom="", tel="", cp="", mun="", est="", col="", dir="", ent="", yy="";
		            NodeList lista = doc.getElementsByTagName("NS1:Destinatario").item(0).getChildNodes();
					for (int i = 0; i < lista.getLength(); i++)
					{
					    Node currentItem = lista.item(i);
					    if(currentItem.getNodeName().equals("Nombre")) {
					    	nom = currentItem.getTextContent();
					    }else if(currentItem.getNodeName().equals("Telefono")) {
					    	tel = currentItem.getTextContent();
					    }else if(currentItem.getNodeName().equals("Municipio")) {
					    	mun = currentItem.getTextContent();
					    }else if(currentItem.getNodeName().equals("Estado")) {
					    	est = currentItem.getTextContent();
					    }else if(currentItem.getNodeName().equals("Colonia")) {
					    	col = currentItem.getTextContent();
					    }else if(currentItem.getNodeName().equals("CP")) {
					    	cp = currentItem.getTextContent();
					    }else if(currentItem.getNodeName().equals("Direccion")) {
					    	dir = currentItem.getTextContent();
					    }else if(currentItem.getNodeName().equals("Entre")) {
					    	ent = currentItem.getTextContent();
					    }else if(currentItem.getNodeName().equals("Y")) {
					    	yy = currentItem.getTextContent();
					    }
					}
					des.setNombre_cliente(nom.length() > 40 ? nom.substring(0, 40) : nom);
					des.setTel_cliente(tel.length() > 15 ? tel.substring(0,15) : tel);
					des.setDelegacion_municipio_cliente(mun.length() > 40 ? mun.substring(0,40) : mun);
					des.setEstado_cliente(est.length() > 40 ? est.substring(0,40) : est);
					des.setColonia_cliente(col.length() > 40 ? col.substring(0,40) : col);
					des.setCalle_cliente(dir.length() > 40 ? dir.substring(0, 40) : dir);
					des.setEntre_calles(ent + " " + yy);
					if(des.getEntre_calles().length() > 40)
						des.setEntre_calles(des.getEntre_calles().substring(0, 40));
					des.setCp_cliente(cp.length() > 5 ? cp.substring(0, 5) : cp);
	            }
	        } catch (SAXException e) {
	        	e.getMessage();
	        } catch (IOException e) {
	        	e.getMessage();
	        } catch (Exception ex) {
	        	ex.getMessage();
	        }
        } catch (ParserConfigurationException e1) {
        	e1.getMessage();
        }
		return des;
	}
	
	public static List<Articulos> obtieneLPsEMD(String xml) {
		List<Articulos> lst = new ArrayList<>();
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = null;
        try {
        	builder = factory.newDocumentBuilder();
            InputSource is = new InputSource();
            is.setCharacterStream(new StringReader(xml));
            try {
	            Document doc = builder.parse(is);
	            String codigo = doc.getElementsByTagName("CodRespuesta").item(0).getTextContent();
	            
	            if(codigo.equals("0")) {
	            	//Obtiene datos para el remitente
		            NodeList lista = doc.getElementsByTagName("LP");
		            for (int i = 0; i < lista.getLength(); i++)
					{
						Articulos art = new Articulos();
						Node currentItem = lista.item(i).getFirstChild();
					    if(currentItem.getNodeName().equals("NumLP")) {
					    	art.setLp(currentItem.getTextContent());
					    	art.setUnidad_medida_dimension("CM");
					    	art.setUnidad_medida_peso("KG");
					    	art.setPeso("1");
					    	art.setAlto("10");
					    	art.setAncho("10");
					    	art.setLargo("10");
					    	lst.add(art);
					    }
					}
	            }
	        } catch (SAXException e) {
	        	e.getMessage();
	        } catch (IOException e) {
	        	e.getMessage();
	        } catch (Exception ex) {
	        	ex.getMessage();
	        }
        } catch (ParserConfigurationException e1) {
        	e1.getMessage();
        }
		return lst;
	}
	
	public static List<Articulos> obtieneLPsEMDFFC(String xml, HttpServletRequest request) {
	    List<Articulos> lst = new ArrayList<>();
	    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

	    try {
	        DocumentBuilder builder = factory.newDocumentBuilder();
	        InputSource is = new InputSource();
	        is.setCharacterStream(new StringReader(xml));

	        Document doc = builder.parse(is);
	        String codigo = doc.getElementsByTagName("CodRespuesta").item(0).getTextContent();

	        if ("0".equals(codigo)) {
	            NodeList lista = doc.getElementsByTagName("LP");
	            for (int i = 0; i < lista.getLength(); i++) {
	                Node currentItem = lista.item(i).getFirstChild();
	                if (currentItem != null && currentItem.getNodeName().equals("NumLP")) {
	                    String numLp = currentItem.getTextContent();

	                    // Validación: si NO empieza con FFC, guarda advertencia en sesión
	                    if (!numLp.startsWith("FFC")) {
	                        request.getSession().setAttribute("LP_WARNING",
	                            "La remisión " + numLp + " no pertenece a una guía FFC.");
	                    }

	                    Articulos art = new Articulos();
	                    art.setLp(numLp);
	                    art.setUnidad_medida_dimension("CM");
	                    art.setUnidad_medida_peso("KG");
	                    art.setPeso("1");
	                    art.setAlto("10");
	                    art.setAncho("10");
	                    art.setLargo("10");
	                    lst.add(art);
	                }
	            }
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return lst;
	}

	public static String validaErrBD(String mensaje) {
		String res = "";
		if(mensaje.toUpperCase().contains("ORA-")) {
			res = "No fue posible realizar la operaci\u00f3n. Integridad de Datos.";
		} else {
			res = mensaje;
		}
		return res;
	}
	public static String tienePrivilegioBuffer(List<Privilegios> lstp, Privilegios priv) {
		StringBuffer privSB = new StringBuffer();	 
		for (Privilegios privilegios : lstp) {
			if (privilegios.getFuncionModulo().equalsIgnoreCase(priv.getFuncionModulo()) &&
					 privilegios.getPerfilId().equals(priv.getPerfilId()) ) {				 
				privSB.append(privilegios.getFuncionOper()+",");
			}
		}
		return privSB.toString() ;
	}
	
	public static Center parseIdCompuestoCenter(String strIdCompuesto, List<?> listCenter) {
		Center center = new Center();
		
		if(strIdCompuesto == null || strIdCompuesto.isEmpty()) {
		    return null;
		}
		
		String[] splitCentroEmp = strIdCompuesto.split(",");
		
		if(splitCentroEmp.length <= 1) {
			return null;
		}
		
		String[] splitCentro = splitCentroEmp[1].split(" ");
		
		if(splitCentro.length < 1) {
			return null;
		}
		
		center = (Center)listCenter.stream().filter(cen -> ((Center)cen).getCentroEmpresa().equals(splitCentroEmp[0]) && ((Center)cen).getCentroId().equals(splitCentro[0]))
				.findAny().orElse(null);
		
		return center;
	}
	
	public static String transformaB64toString(String xml) {
		 byte[] decodeData = Base64.decodeBase64(xml);
		 return new String(decodeData, StandardCharsets.UTF_8);
	}
	
	public static String transformaStringtoB64(String xml) {
		byte[] bytes = Base64.encodeBase64(xml.getBytes(StandardCharsets.UTF_8));
		return new String(bytes);
	}
	
	public static ClientHttpRequestFactory getClientHttpRequestFactory() 
	{
	    HttpComponentsClientHttpRequestFactory clientHttpRequestFactory = new HttpComponentsClientHttpRequestFactory();
	    //Connect timeout
	    clientHttpRequestFactory.setConnectTimeout(65000);
	    //Read timeout
	    clientHttpRequestFactory.setReadTimeout(65000);
	    return clientHttpRequestFactory;
	}
	
	public static ClientHttpRequestFactory getClientHttpRequestFactoryNoSSL(){
        try {
            TrustStrategy acceptingTrustStrategy = (X509Certificate[] chain, String authType) -> {
                return true;
            };
            SSLContext sslContext = org.apache.http.ssl.SSLContexts.custom().loadTrustMaterial(null, acceptingTrustStrategy).build();
            SSLConnectionSocketFactory csf = new SSLConnectionSocketFactory(sslContext, new NoopHostnameVerifier());
            CloseableHttpClient httpClient = HttpClients.custom().setSSLSocketFactory(csf).build();
            HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory();
            requestFactory.setHttpClient(httpClient);
            return requestFactory;
        } catch (KeyManagementException | NoSuchAlgorithmException | KeyStoreException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return null;
	}
	
	public static boolean equalsIgnoreCaseStrs(String s1, String s2) {
	    if(s1 == null) {
	        s1 = "";
	    }
	    if(s2 == null) {
	        s2 = "";
	    }
	    return s1.equalsIgnoreCase(s2);
	}
	
	public static Float parseFloat(String str) {
	    try {
	        return Float.parseFloat(str.trim());
	    }catch(Exception e) {
	        return null;
	    }
	}
	
	public static Boolean parseBoolean(String str) {
        try {
            return Boolean.parseBoolean(str.trim());
        }catch(Exception e) {
            return null;
        }
    }
	
	public static Integer parseInt(String str) {
        try {
            return Integer.parseInt(str.trim());
        }catch(Exception e) {
            return null;
        }
    }
	
	public static Double parseDouble(String str) {
        try {
            return Double.parseDouble(str.trim());
        }catch(Exception e) {
            return null;
        }
    }
	
}