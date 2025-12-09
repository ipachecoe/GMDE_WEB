<!DOCTYPE html>
<%@ taglib prefix="s" uri="/struts-tags" %>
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
	
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
	
	
	<meta name="viewport" content="width=device-width, initial-scale=1.0,user-scalable=no">
  
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/util.js"></script>
		
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>	
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>	
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/bootstrap.min.js"></script>
	<script type="text/javascript" src="${pageContext.request.contextPath}/jsp/app3pl/js/html5qrcode.min.js"></script>
<%-- 	<script type="text/javascript" src="${pageContext.request.contextPath}/jsp/app3pl/js/html5-qrcode.min.js"></script> --%>

	
	
	<script type="text/javascript">
		$(window).load(function() {
		    $(".loader").fadeOut("slow");
		});
	</script>
	<script type="text/javascript">
	function consultar() {
		var guia = $('#_variable').val();
		if (!guia) return;
		evaluarDatos(guia);
	}
	
	function onScanSuccess(qrCodeMessage) {
		evaluarDatos(qrCodeMessage);
	}

	function evaluarDatos(mensaje) {		
		$(".loader").fadeIn();
		document.getElementById("_datosQR").value = mensaje;
		document.getElementById('seguimiento').action = "${pageContext.request.contextPath}/Guia/seguimiento-agregaGuiaSeguimiento.action";
		document.getElementById('seguimiento').submit();
	}
	
	function guardarDatos(mensaje) {
		$(".loader").fadeIn();
		document.getElementById('seguimiento').action = "${pageContext.request.contextPath}/Guia/seguimiento-avanzaEstatus.action";
		document.getElementById('seguimiento').submit();
	}
	
	function ocultarScan(){
		if ( $('#apoyo').hasClass('oculta') ){
			$('#apoyo').removeClass('oculta');
			obtieneCamaras().then(camara => {
				if (camara) {
					html5QrCode = new Html5Qrcode('readerQR'); 
					html5QrCode.start(camara, { fps: 10, qrbox: 250 }, onScanSuccess);
				}
			});
		} else {
			$('#apoyo').addClass('oculta');
			html5QrCode.stop().then(() => {}).catch(() => {});
		}
	}
	
	function obtieneCamaras() {
		return new Promise(resolve => {
			Html5Qrcode.getCameras().then(devices => {
				resolve(devices && devices.length > 0 ? devices[0].id : null);
			}).catch(err => {
			  	resolve(null);
			});	
		})
	}
		
	</script>
	
	<style>
	
	@media screen and (max-device-width: 767px) {
	
		td:nth-of-type(1):before { content: "Fecha"; }
		td:nth-of-type(2):before { content: "Centro"; }
		td:nth-of-type(3):before { content: "3PL"; }
		td:nth-of-type(4):before { content: "Id Tran"; }
		td:nth-of-type(5):before { content: "Remision"; }
		td:nth-of-type(6):before { content: "Referencia"; }
		td:nth-of-type(7):before { content: "Causa"; }
		/*td:nth-of-type(8):before { content: "Resuelto"; }*/
	}

.container {
  width: 100%;
  margin-top: 60px;
  
}

.oculta{
   display: none;
 }

.progressbar {
  counter-reset: step;
}
.progressbar li {
  list-style: none;
  display: inline-block;
  width: 16.00%;
  position: relative;
  text-align: center;
  cursor: pointer;
}
.progressbar li:before {
  content: "";
  counter-increment: step;
  width: 30px;
  height: 30px;
  line-height : 30px;
  border: 1px solid #ddd;
  border-radius: 100%;
  display: block;
  text-align: center;
  margin: 0 auto 10px auto;
  background-color: #fff;
}
.progressbar li:after {
  content: "";
  position: absolute;
  width: 100%;
  height: 1px;
  background-color: #E10098;
  top: 15px;
  left: -50%;
  z-index : -1;
}
.progressbar li:first-child:after {
  content: none;
}
.progressbar li.active {
  color: #E10098;
}
.progressbar li.active:before {
  border-color: #E10098;
} 
.progressbar li.active + li:after {
  background-color: #E10098;
}
	
	</style>
	
</head>
<body>
	<div class="loader"></div>
 <%@include file="/jsp/menu.jsp"%>
 

			
	<!--section id="content" -->
				
	<div class="area">
		
		<!-- titulo desktop -->
		<div class="lt11grisD">
			<ul class="tituloDesktop">
				<li>Gu&iacute;as<li>
				<li>&nbsp;&gt;&nbsp;</li>
				<li class="tituloDesktopRosa">Seguimiento </li>
			</ul>
		</div>
	
		<div class="botonGris02M">Seguimiento C&C Sub</div>
	
		<!-- notificaciones -->
		<s:if test="getFieldErrors().get('OK') != null">
			<div class="cuadroVerde" id="mi_msj_ok">	<p><s:text name="getFieldErrors().get('OK')"> </s:text>
			</p><img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');">
		    </div>
		</s:if>
		<s:if test="getFieldErrors().get('errors') != null">
			<div class="cuadroRojo" id="mi_msj_err"> 
			<p><s:text name="getFieldErrors().get('errors')"></s:text></p>
			 <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');"></div>
		</s:if>
		
		
		<s:form name="seguimiento" id="seguimiento" action="seguimiento-ccSuburbia" namespace="/Guia" method="post" >
				<div class="area2">
				<div class="botonGris02">Seguimiento C&C Sub</div>
				<div class="obliga"><span>* Datos obligatorios</span></div>
		
				<input type="hidden" name="datosQR" id="_datosQR">		
				
				<div class="fondoForm">
		    		<br/>
		    		
		    		<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Gu&iacute;a:</li>
						<li class="rformaTexto">
							<input type="text" id="_variable" value="${variable}" name="variable" class="campo" maxlength="30"
							oninput="myMaxLength(this, 30);" />
						</li>
						<li >
							 <button type="button"  id="btConsulta" onclick="ocultarScan();">
							 	<img src="${pageContext.request.contextPath}/img/barcode.png" width="30" height="20" />
							 </button>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_variable') != null">
								<s:property value="getFieldErrors().get('err_variable')[0]" />
								<script>
									document.getElementById('_variable').focus();
								</script>
							</s:if>
						</li>
						
						
					</ul>
					
					<div id="apoyo" class="oculta" style="text-align: center;margin-bottom: 20px; width:95%">
						<div id="readerQR" style="display: inline-block; position: relative; padding: 0px; border: 1px solid silver;"></div>
					<br>
				</div>
					
					
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Repartidor:</li>
						<li class="rformaTexto">
							<input type="text" id="_repartidor"  value="${repartidor}" name="repartidor" class="campo" maxlength="30"
								oninput="myMaxLength(this,30);" />
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_repartidor') != null">
								<s:property value="getFieldErrors().get('err_repartidor')[0]" />
								<script>
									document.getElementById('_repartidor').focus();
								</script>
							</s:if>
						</li>
					</ul>
					
					
		    		<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Causal:</li>
						<li class="rformaTexto">						
							<s:select name="causal" id="motivoId" cssClass="campo" headerValue="-- SELECCIONA --"
								list="#session.CAUSALES" listKey="causal" listValue="motivoDesc"
								headerKey="" />
								
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_causalID') != null">
								<s:property value="getFieldErrors().get('err_causalID')[0]"/>
								<script>document.getElementById('causalID').focus();</script>
							</s:if>
						</li>
					</ul>
							
				</div>
				<br/><br/>
				<div class="secBotones">
					<button type="button" class="botonRosaM" id="btConsulta" onclick="consultar();">Agregar</button>
				</div>
						
			   <br/>
				
			
			<br>
			 <ul class="">
				<li class="lt14ngro">Gu&iacute;as agregadas: ${numeroGuias}</li>
			</ul>
			<br>
			<div class="capaTablaResp">
						<table id="genericTable" role="table" class="tablaResp">
							<thead role="rowgroup">
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">Gu&iacute;a</th>
									<th role="columnheader">Centro Origen</th>
									<th role="columnheader">Centro Destino</th>
									<th role="columnheader">Fecha Creaci&oacute;n</th>
									<th role="columnheader">Referencia</th>
									<th role="columnheader">Causal</th>
									<th role="columnheader">Estatus </th>
									<th role="columnheader"> Remover</th>
								</tr>
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">
										<input id="fecha_filtro"type="text" name="filtro" class="campoFiltro" onkeyup="FunctionFiltro(0, this.id)"/>
									</th>
									<th role="columnheader">
										<input id="centro_filtro"type="text" name="filtro" class="campoFiltro" onkeyup="FunctionFiltro(1, this.id)"/>
									</th>
									<th role="columnheader">
										<input id="trespl_filtro"type="text" name="filtro" class="campoFiltro" onkeyup="FunctionFiltro(2, this.id)"/>
									</th>
									<th role="columnheader">
										<input id="trans_filtro"type="text" name="filtro" class="campoFiltro" onkeyup="FunctionFiltro(3, this.id)"/>	
									</th>
									<th role="columnheader">
										<input id="remision_filtro"type="text" name="filtro" class="campoFiltro" onkeyup="FunctionFiltro(4, this.id)"/>
									</th>
									<th role="columnheader">
										<input id="referencia_filtro"type="text" name="filtro" class="campoFiltro" onkeyup="FunctionFiltro(5, this.id)"/>
									</th>
									<th role="columnheader"></th>
									<th role="columnheader"></th>
									
								</tr>
							</thead>
							<tbody role="rowgroup">
							 <s:iterator value="%{#session.LISTA_GUIA}" >
								<tr role="row" class="renglonRegistro">
									<td role="cell" class="renglonCelda"><s:property value="idGuia"/>	</td>
									<td role="cell" class="renglonCelda"><s:property value="centroOrigen"/>	</td>									
									<td role="cell" class="renglonCelda"><s:property value="centroDestino"/> </td>
									<td role="cell" class="renglonCelda"><s:property value="fechaCreacion"/>	</td>
									<td role="cell" class="renglonCelda"><s:property value="referencia"/> </td>
									<td role="cell" class="renglonCelda"><s:property value="motivo"/>	</td>
									<td role="cell" class="renglonCelda">
										<center>
													<s:a action="seguimiento-checaStatus" cssClass="lt13rosa" namespace="/Guia" onclick="showLoader();loadIdCom()">
														<img src="${pageContext.request.contextPath}/img/view.png" width="30" height="20">
														<s:param name="currentGuia" value="idGuia" />
														<s:param name="currentStatus" value="estatus" />
													</s:a>
										</center>
									</td>
								</tr>
							 </s:iterator>								 						
							</tbody>
						</table>
						
					</div>
						<br/><br/>
					<div class="secBotones">
							<button type="button" class="botonRosaM" id="btConsulta" onclick="guardarDatos();">Guardar</button>
					</div>
				<br/>
			<br/>		
	
	<s:if test = "currentGuia!=''">		
						<div class="container">
	  <ul class="">
	  <li class="lt14ngro">Gu&iacute;a: ${currentGuia}</li>
	  </ul>
      <ul class="progressbar">
        <li class="${clase_estep1} lt14ngro">IMPRESA</li>
        <li class="${clase_estep2} lt14ngro">RECOLECTADO</li>
        <li class="${clase_estep3} lt14ngro "> LLEGACEDIS</li>
        <li class="${clase_estep4} lt14ngro">SALECEDIS</li>
        <li class="${clase_estep5} lt14ngro" >ENTREGADO</li>
      </ul>
    </div>
     </s:if>
			<br/>
			<br/>	
			
					
				</div>
				
		
  
  
  
  

			<br/>
			
					
		<br/>
			<br/>
				
		
		</s:form>		
	  
	</div>
</body>
</html>