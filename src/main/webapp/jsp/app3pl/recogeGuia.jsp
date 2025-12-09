<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"%>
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
			td:nth-of-type(1):before { content: "#"; }
			td:nth-of-type(2):before { content: "Guia ID"; }
			td:nth-of-type(3):before { content: "Borrar"; }
		}
	</style>
</head>
<body>
	<div class="loader"></div>
<%@include file="/jsp/menu.jsp"%>

	<s:form name="recolectar" id="recolectar" action="recolectar-confirmarRecogido" namespace="/Paqueteria" method="post" onsubmit="showLoader();">
			<!--section id="content" -->
				
	<div class="area">
		
			<!-- titulo desktop -->
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>Mensajer&iacute;a<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Recolectar</li>
				</ul>
			</div>
		
			<div class="botonGris02M">Recolectar paquete</div>
		
			<!-- notificaciones -->
			<s:if test="getFieldErrors().get('msg_ok') != null">
			<div class="cuadroVerde" id="mi_msj_ok">
				<p><s:text name="getFieldErrors().get('msg_ok')"/></p>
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
			<div class="cuadroAmarillo" id="mi_msj_war"> <p><s:text name="getFieldErrors().get('msg_war')"/></p>
			<img src="${pageContext.request.contextPath}/img/liv-close-amaM.png" onclick="cerrar('mi_msj_war');"></div>
			</s:if>
			<div class="area2">
				<div class="botonGris02">Recolectar paquete</div>
				<div class="obliga"><span>* Datos obligatorios</span></div>
						
				<div class="fondoForm">
		    		<br/>
		    		
		    		<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Centro de Recolecci&oacute;n:</li>
						<li class="rformaTexto">
							<input type="text" id="_milista" class="campo" name="strIdCompuesto" 
								value="${strIdCompuesto}" list="_centros" placeholder="-- SELECCIONA --" >
							<datalist id="_centros">
								<s:iterator id="lcen" value="#attr.SESION_LIST_CENTER" status="i">
									<option value="<s:text name="#lcen.centroEmpresa"/>,<s:text name="#lcen.centroNombre"/>" >
								</s:iterator>
							</datalist>	
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('msg_center') != null"><s:property value="getFieldErrors().get('msg_center')[0]"/><script>document.getElementById('_usoCFDI').focus();</script></s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Gu&iacute;a ID:</li>
						<li class="rformaTexto">
							<s:textfield name="strGuiaId" id="_strGuiaId" cssClass="campo" maxlength="27" />
							
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('msg_guiaid') != null"><s:property value="getFieldErrors().get('msg_guiaid')[0]"/><script>document.getElementById('_strGuiaId').focus();</script></s:if>
						</li>
					</ul>
		    
		    		<br/>
				</div>	
				<br>	
				<div class="fondoForm">
		    		<br/>
		    		
		    		<div id="secTabla" class="capaTablaResp">
		    			<table id="genericTable" role="table" class="tablaResp">
		    				<thead role="rowgroup">
		    					<tr role="row" class="leyendaPagsD">
									<th role="columnheader">#</th>
									<th role="columnheader">Guia ID</th>
									<th role="columnheader">Borrar</th>
								</tr>
		    				</thead>
		    				<tbody role="rowgroup">
								<s:iterator id="guiaRow" value="#attr.SESION_LIST_GUIAS" status="rowStatus">  
									<tr role="row" class="renglonRegistro">						
										<td role="cell" class="renglonCelda"><s:text name="%{#rowStatus.index + 1}"/></td>													
										<td role="cell" class="renglonCelda"><s:text name="#guiaRow"/></td>
										<td role="cell" class="renglonCelda">
											<center>													
												<s:a action="recolectar-deleteGuiaId" cssClass="lt13rosa" namespace="/Paqueteria" onclick="showLoader()">
													<img src="${pageContext.request.contextPath}/img/delete.jpg" width="20" height="20">
													<s:param name="strGuiaId" value="#guiaRow" />
													<s:param name="strIdComParam" value="strIdCompuesto" />
												</s:a>
											</center>
										</td>
									</tr>
								</s:iterator>
								
							</tbody>
		    			</table>
		    		</div>
		    
		    		<br/>
				</div>
				<br>		
			</div>
			
			<br/>
			
			<div class="secBotones">
				<button class="botonRosaM" id="benviar" >Finalizar Escaneo</button>
			</div>
				
	</div>
	
	</s:form>
	<script type="text/javascript">
	/* $(document).ready(function () {
	    $('body').bind('cut copy paste', function (e) {
	        e.preventDefault();
	    });	   
	}); */
	function setIdCompuesto(){
		
		idCompuesto = document.getElementById('_strCenterId').value;
		console.log(idCompuesto);
		if(idCompuesto != null && idCompuesto != ''){
			document.getElementById('_strGuiaId').disabled = false;
			document.getElementById("_strGuiaId").focus();
		}else{
			document.getElementById('_strGuiaId').disabled = true;
			document.getElementById("_strCenterId").focus();
		}
	}
	document.getElementById('_strGuiaId').addEventListener("keyup", function (evt) {
		guiaId = document.getElementById('_strGuiaId').value;
		if(guiaId.length == 22){			
			console.log("manda add guiaid");
			document.getElementById('recolectar').action = 'recolectar-addScanGuiaAdd.action';
			document.getElementById('recolectar').submit();
		}
	}, false);
	</script>
</body>
</html>