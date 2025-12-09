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
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/BrowserPrint-2.0.0.75.min.js"></script>
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/printZPL.js"></script>
	
	<script type="text/javascript">
	    $(window).load(function() {
	        $(".loader").fadeOut("slow");
	    });
	</script>
	<style>
	
	@media screen and (max-device-width: 767px) {
	
		td:nth-of-type(1):before { content: "Micrositio"; }
		td:nth-of-type(2):before { content: "VersionQA"; }
		td:nth-of-type(3):before { content: "Fuentes QA"; }
		td:nth-of-type(4):before { content: "EAR QA"; }
		td:nth-of-type(5):before { content: "Fecha upd QA"; }
		td:nth-of-type(6):before { content: "VersionPRO"; }
		td:nth-of-type(7):before { content: "Fuentes PROD"; }
		td:nth-of-type(8):before { content: "EAR PROD"; }
		td:nth-of-type(9):before { content: "Fecha upd PROD"; }
	}
	
	
	</style>
	
</head>
<body>
<div class="loader"></div>
<%@include file="/jsp/menu.jsp"%>

	<s:form name="login" id="login" action="login-version" namespace="/Login" method="post" onsubmit="showLoader();">
		<div class="area">
			<!-- titulo desktop -->
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>Versiones<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Consultar Versiones</li>
				</ul>
			</div>
		
			<div class="botonGris02M">Consulta de Versiones</div>
			
			<!-- notificaciones -->
			<s:if test="getFieldErrors().get('errors') != null">
				<div class="cuadroRojo" id="mi_msj_err"> <p><s:text name="getFieldErrors().get('errors')"></s:text></p> <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');"></div>
			</s:if>
			<s:if test="getFieldErrors().get('ok') != null">
				<div class="cuadroVerde" id="mi_msj_ok"> <p><s:text name="getFieldErrors().get('ok')"></s:text></p> <img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');"></div>
			</s:if>
			<s:if test="getFieldErrors().get('warning') != null">
				<div class="cuadroAmarillo" id="mi_msj_war"> <p><s:text name="getFieldErrors().get('warning')"></s:text></p> <img src="${pageContext.request.contextPath}/img/liv-close-amaM.png" onclick="cerrar('mi_msj_war');"></div>
			</s:if>
			
			<div class="area2">
				<div class="botonGris02">Consulta de Versiones</div>
				
				<div class="fondoForm">	
					<s:if test="#attr.SESION_VERSIONES != null">
						<div style="width: 100%; overflow: auto;">
						<table role="table" class="tablaResp" id="genericTable">
							<thead role="rowgroup">
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">Microservicio</th>
									<th role="columnheader">Versi&oacute;n QA</th>
									<th role="columnheader">Fuentes QA</th>
									<th role="columnheader">EAR QA</th>
									<th role="columnheader">Fecha upd QA</th>
									<th role="columnheader">Versi&oacute;n PROD</th>
									<th role="columnheader">Fuentes PROD</th>
									<th role="columnheader">EAR PROD</th>
									<th role="columnheader">Fecha upd PROD</th>
								</tr>
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader"><input type="text" id="_mic" class="campoFiltro" onkeyup="FunctionFiltro(0, this.id);"/></th>
									<th role="columnheader"><input type="text" id="_vqa" class="campoFiltro" onkeyup="FunctionFiltro(1, this.id);"/></th>
									<th role="columnheader"><input type="text" id="_fqa" class="campoFiltro" onkeyup="FunctionFiltro(2, this.id);"/></th>
									<th role="columnheader"><input type="text" id="_eqa" class="campoFiltro" onkeyup="FunctionFiltro(3, this.id);"/></th>
									<th role="columnheader"><input type="text" id="_dqa" class="campoFiltro" onkeyup="FunctionFiltro(4, this.id);"/></th>
									<th role="columnheader"><input type="text" id="_vpr" class="campoFiltro" onkeyup="FunctionFiltro(5, this.id);"/></th>
									<th role="columnheader"><input type="text" id="_fpr" class="campoFiltro" onkeyup="FunctionFiltro(6, this.id);"/></th>
									<th role="columnheader"><input type="text" id="_epr" class="campoFiltro" onkeyup="FunctionFiltro(7, this.id);"/></th>
									<th role="columnheader"><input type="text" id="_dpr" class="campoFiltro" onkeyup="FunctionFiltro(8, this.id);"/></th>
								</tr>
							</thead>
							<tbody role="rowgroup">
								<s:iterator id="vRow" value="#attr.SESION_VERSIONES" status="i">
								<tr role="row" class="renglonRegistro">
									<td role="cell" class="renglonCelda"><s:text name="#vRow.microservicio"/></td>
									<td role="cell" class="renglonCelda"><s:text name="#vRow.versionQA"/></td>
									<td role="cell" class="renglonCelda"><s:text name="#vRow.fuentesQA"/></td>
									<td role="cell" class="renglonCelda"><s:text name="#vRow.earQA"/></td>
									<td role="cell" class="renglonCelda"><s:text name="#vRow.sFechaQA"/></td>
									<td role="cell" class="renglonCelda"><s:text name="#vRow.versionPRO"/></td>
									<td role="cell" class="renglonCelda"><s:text name="#vRow.fuentesPRO"/></td>
									<td role="cell" class="renglonCelda"><s:text name="#vRow.earPRO"/></td>
									<td role="cell" class="renglonCelda"><s:text name="#vRow.sFechaPRO"/></td>
								</tr>
								</s:iterator>
							</tbody>
						</table>
						</div>
			    	</s:if>
			    	<br/>
				</div>	
				<br/>				
			</div>
			<br/>
		</div>
	</s:form>
</body>
</html>