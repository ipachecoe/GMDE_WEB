<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="s" uri="/struts-tags" %>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
	<meta http-equiv="X-UA-Compatible" content="IE=edge">
	<meta http-equiv="Expires" content="never">
	<meta http-equiv="CACHE-CONTROL" content="Private">
	<title>4PL Liverpool</title>
	<!-- Cargamos Jquery desde su directorio CDN -->
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/basicos.css">
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/movil.css" media="(max-device-width:767px)">
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/desktop.css" media="(min-device-width:768px)">		
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/fonts.css">
	
	<meta name="viewport" content="width=device-width, initial-scale=1.0,user-scalable=no">
  
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/util.js"></script>
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>	
	<script type="text/javascript">
		$(window).load(function() {
		    $(".loader").fadeOut("slow");
		});
		document.addEventListener("contextmenu", function(e){
		    e.preventDefault();
		}, false);
	</script>
	
	<style>
	
	@media screen and (max-device-width: 767px) {
		
		td:nth-of-type(1):before { content: "Delivery"; }
		td:nth-of-type(2):before { content: "Guia"; }
		td:nth-of-type(3):before { content: "Domicilio"; }
		td:nth-of-type(4):before { content: "Cliente"; }
		td:nth-of-type(5):before { content: "Referencia"; }
		
	
	}
	
	</style>
	
</head>
<body>
	<div class="loader"></div>
	<%@include file="/jsp/menuSinLogout.jsp"%>

  	<s:form id="formEntrega" action="entregar-showDetail" namespace="/Paqueteria"  method="post" onsubmit="showLoader();">
  				
	<!--section id="content" -->
				
	<div class="area">
		
			<!-- titulo desktop -->
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>Mensajer&iacute;a<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Entrega</li>
				</ul>
			</div>
		
			<div class="botonGris02M">Entrega de Paqueter&iacute;a</div>
		
			<!-- notificaciones -->
			<s:if test="getFieldErrors().get('msg_ok') != null">
			<div class="cuadroVerde" id="mi_msj_ok">
				<p><s:text name="getFieldErrors().get('msg_ok')"></s:text></p>
				<img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png"
					onclick="cerrar('mi_msj_ok');">
			</div>
			</s:if>
			<s:if test="getFieldErrors().get('msg_err') != null">
			<div class="cuadroRojo" id="mi_msj_err">
				<p><s:text name="getFieldErrors().get('msg_err')"></s:text></p>
				<img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png"
					onclick="cerrar('mi_msj_err');">
			</div>			
			</s:if>
			<s:if test="getFieldErrors().get('msg_war') != null">
			<div class="cuadroAmarillo" id="mi_msj_war"> <p><s:text name="getFieldErrors().get('msg_war')"></s:text></p>
			<img src="${pageContext.request.contextPath}/img/liv-close-amaM.png" onclick="cerrar('mi_msj_war');"></div>
			</s:if>
			
			<div class="area2">
				<div class="botonGris02">Entrega de Paqueter&iacute;a</div>
				<br/>
				<div class="fondoForm capaTablaResp">
		    		<br/>
		    		
		    		<br/>
		    		<br/>
						<table role="table" class="tablaResp">
							<thead role="rowgroup">
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">Delivery</th>
									<th role="columnheader">Gu&iacute;a</th>
									<th role="columnheader">Domicilio</th>
									<th role="columnheader">Cliente</th>
									<th role="columnheader">Referencia</th>									
								</tr>
							</thead>
							<tbody role="rowgroup">
								<s:if test="%{#session.LISTA_GUIA != null}">
									<s:iterator id="guia" value="%{#session.LISTA_GUIA}">
										<tr role="row" class="renglonRegistro">
											<td role="cell" class="renglonCelda">
											    <s:if test="%{#guia.guiaEstatus.guiaEstatus == 'ENRUTA'}">
											    	En Ruta
											    </s:if>
											    <s:else>
											    	<s:a action="entregar-initTracking" cssClass="lt13rosa" namespace="/Paqueteria" onclick="showLoader();">
														<img src="${pageContext.request.contextPath}/img/delivery.png" width="20" height="20">
														<s:param name="strGuiaId" value="#guia.guiaEstatus.guiaID" />
														<s:param name="strEmp" value="#guia.guiaEstatus.centroEmpresa" />
														<s:param name="str3PL" value="#guia.guiaEstatus._3PLID" />
														<s:param name="strCentro" value="#guia.guiaEstatus.centroID" />
														
													</s:a>
											    </s:else>																								
											</td>
											<td role="cell" class="renglonCelda">
												<s:a action="entregar-showDetail" cssClass="lt13rosa" namespace="/Paqueteria" onclick="showLoader();">												
													<s:property value="#guia.guiaEstatus.guiaID"/>
													<%-- <s:param name="entregaGuia.guiaEstatus.centroID" value="#guia.guiaEstatus.centroID" />
													<s:param name="entregaGuia.guiaEstatus.centroEmpresa" value="#guia.guiaEstatus.centroEmpresa" />
													<s:param name="entregaGuia.guiaEstatus.guiaID" value="#guia.guiaEstatus.guiaID" />
													<s:param name="entregaGuia.guiaEstatus._3PLID" value="#guia.guiaEstatus._3PLID" />
													<s:param name="entregaGuia.guiaEstatus.guiaEstatusIDUsuario4PL" value="#guia.guiaEstatus.guiaEstatusIDUsuario4PL" />
													<s:param name="entregaGuia.guiaEstatus.guiaEstatusIDUsuario3PL" value="#guia.guiaEstatus.guiaEstatusIDUsuario3PL" />
													
													<s:param name="entregaGuia.strDestino" value="#guia.strDestino" />
													<s:param name="entregaGuia.strCliente" value="#guia.strCliente" />
													<s:param name="entregaGuia.strRef" value="#guia.strRef" /> --%>		
													<s:param name="strGuiaId" value="#guia.guiaEstatus.guiaID" />
													<s:param name="strGuiaId" value="#guia.guiaEstatus.guiaID" />
													<s:param name="strEmp" value="#guia.guiaEstatus.centroEmpresa" />
													<s:param name="str3PL" value="#guia.guiaEstatus._3PLID" />
													<s:param name="strCentro" value="#guia.guiaEstatus.centroID" />
																				
												</s:a>
											</td>											
											<td role="cell" class="renglonCelda"><s:text name="#guia.strDestino" /></td>
											<td role="cell" class="renglonCelda"><s:text name="#guia.strCliente" /></td>
											<td role="cell" class="renglonCelda"><s:text name="#guia.strRef" /></td>											
										</tr>
									</s:iterator>
								</s:if>
							</tbody>
						</table>
					<br/>
		    		<br/>
					
				</div>	
				<br>				
			</div>
			
			<br/>
				
	</div>
	
  	</s:form>
	<script type="text/javascript">
	$(document).ready(function () {
	    $('body').bind('cut copy paste', function (e) {
	        e.preventDefault();
	    });	   
	});
	</script>
</body>
</html>