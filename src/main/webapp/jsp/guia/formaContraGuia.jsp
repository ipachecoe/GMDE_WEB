<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="s" uri="/struts-tags" %>
<!DOCTYPE html>
<html>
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
	<script type="text/javascript">

	function guardaGuia(){
		$(".loader").fadeIn();
		document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-guardaGuia.action";
		document.getElementById('guia').submit();
	}
	
		function agregar(){
			$(".loader").fadeIn();
			document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-agregaArticulo.action";
    		document.getElementById('guia').submit();
		}
		function eliminar(lp){
			$(".loader").fadeIn();
			document.getElementById('_lp').value = lp;
			document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-eliminaArticulo.action";
    		document.getElementById('guia').submit();
		}
		function editar(lp){
			$(".loader").fadeIn();
			document.getElementById('_lp').value = lp;
			document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-editarArticulo.action";
    		document.getElementById('guia').submit();
		}
		function anular(){
			$(".loader").fadeIn();
			document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-initGuiaForma.action";
    		document.getElementById('guia').submit();
		}
		function consultaContraguia(){
			$(".loader").fadeIn();
			document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-consultaContraguia.action";
    		document.getElementById('guia').submit();
		}
		function obtenerCentros3PL(){
			$(".loader").fadeIn();
			document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-obtenerCentros3PL.action?regreso=formaContraGuia";
			document.getElementById('guia').submit();
		}
		function solicitudContraguia(){
			$(".loader").fadeIn();
			document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-solicitudContraguia.action";
			document.getElementById('guia').submit();
		}
	</script>
	
</head>
<body>
<div class="loader"></div>
<%@include file="/jsp/menu.jsp"%>

 	<s:form name="guia" id="guia" action="guia-consultaContraguia" namespace="/Guia" method="post" onsubmit="showLoader();">
 		<s:hidden name="isContraguia" value="true"></s:hidden>
 		<!--section id="content" -->
	<select id="selected_device" onchange=onDeviceSelected(this); style="display:none;"></select>			
	<div class="area">
		
			<!-- titulo desktop -->
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>Gu&iacute;as<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Generar Contragu&iacute;as MKP</li>
				</ul>
			</div>
			
			<div class="botonGris02M">Generaci&oacute;n de Contragu&iacute;as MKP</div>
		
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
			<s:if test="getFieldErrors().get('contraguia') != null">				
				<div class="cuadroVerde" id="mi_msj_war"> <p><s:text name="getFieldErrors().get('contraguia')"></s:text></p> <img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_war');"></div>
			</s:if>
			
			<div class="area2">
				<div class="botonGris02">Generaci&oacute;n de Contragu&iacute;as MKP</div>
				<div class="obliga"><span>* Datos obligatorios</span></div>
				
				<div class="fondoForm">
		    		<br/>
		    		<s:if test="sol.guiaid != null && !sol.guiaid.equals(\"\")">
		    		<ul class="renglonForma">
							<li class="lt14ngro">Gu&iacute;a:</li>
						<li class="rformaTexto">
							<input type="text" name="sol.guiaid" class="campo" id="_guia" value="${sol.guiaid}" readonly>
						</li>
					</ul>
		    		<ul class="renglonForma">
							<li class="lt14ngro">3PL:</li>
						<li class="rformaTexto">
							<s:select name="sol.pl3.id" id="_pl3id" cssClass="campo" 
							listKey="_3PLID" listValue="_3PLNombre" list="#session.SESION_3PL"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_pl3id') != null">
								<s:property value="getFieldErrors().get('err_pl3id')[0]"/>
								<script>document.getElementById('_pl3id').focus();</script>
							</s:if>
						</li>
					</ul>
		    		</s:if>
		    		
		    		<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Remisi&oacute;n:</li>
						<li class="rformaTexto">
							<s:if test="sol.guiaid != null && !sol.guiaid.equals(\"\")">
								<input type="text" name="sol.hdr.remitente.remision" class="campo" id="_remision" value="${sol.hdr.remitente.remision}"
								maxlength="10" oninput="myMaxLength(this,10);"/>
							</s:if>
							<s:else>
								<input type="text" name="sol.hdr.remitente.remision" class="campo" id="_remision" value="${sol.hdr.remitente.remision}"
								maxlength="10" onkeypress="return onlyNumbers(event);" onkeyup="numberMobile(event);" oninput="myMaxLength(this,10);"
								onblur="consultaContraguia();"/>
							</s:else>
						</li>
						<li class="lt13rojo">
						<s:if test="getFieldErrors().get('err_remision') != null">
							<s:property value="getFieldErrors().get('err_remision')[0]" />
							<script>
								document.getElementById('_remision').focus();
							</script>
						</s:if></li>
					</ul>
						<s:if test="getFieldErrors().get('contraguia') != null">
						<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Seller Externo</li>
							<li class="rformaTexto">			
								<button class="botonRosaM" id="benviar"  type="button" onclick="solicitudContraguia();" >Solicitar</button>
							</li>
						</ul>
					</s:if>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Referencia:</li>
						<li class="rformaTexto">
							<input type="text" name="sol.hdr.remitente.referencia" class="campo" id="_referencia" value="${sol.hdr.remitente.referencia}"
							maxlength="20" onkeypress="return onlyAlfaNumerics(event);" onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" 
							oninput="myMaxLength(this,20);"/>
						</li>
						<li class="lt13rojo">
						<s:if test="getFieldErrors().get('err_referencia') != null"><s:property value="getFieldErrors().get('err_referencia')[0]" /><script>document.getElementById('_referencia').focus();</script>
						</s:if></li>
					</ul>
					
					<s:if test="isAdmin()">
					<ul class="renglonForma">
						<li class="lt14ngro">Empresa:</li>
						<li class="rformaTexto">						
							<s:select name="empresa" id="empresaID" cssClass="campo" headerValue="-- SELECCIONA --"
								list="#session.SESION_EMPRESAS" listKey="empresaId" listValue="empresaNom"
								headerKey="" onchange="obtenerCentros3PL();"/>
								
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_empresaID') != null">
								<s:property value="getFieldErrors().get('err_empresaID')[0]"/>
								<script>document.getElementById('empresaID').focus();</script>
							</s:if>
						</li>
					</ul>
					</s:if>
					
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Centro:</li>
						<li class="rformaTexto">
							<input type="text" id="_milista" class="campo" name="sol.hdr.remitente.idcompuesto" autocomplete="off"
								value="${sol.hdr.remitente.idcompuesto}" list="_centros" placeholder="-- SELECCIONA --">
							<datalist id="_centros">
								<s:iterator id="lcen" value="#session.SESION_CENTROS" status="i">
									<option value="<s:text name="#lcen.centroNombre"/>">
								</s:iterator>
							</datalist>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_centro') != null">
								<s:property value="getFieldErrors().get('err_centro')[0]"/>
							</s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Destinatario:</li>
						<li class="rformaTexto">
							<s:hidden name="sol.hdr.destinatario.centroEmpresa"></s:hidden>
							<s:hidden name="sol.hdr.destinatario.centroIDEntrega"></s:hidden>
							<input type="text" name="sol.hdr.destinatario.nombre_cliente" class="campo" maxlength="40" id="_nombre" value="${sol.hdr.destinatario.nombre_cliente }"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,40);" onkeypress="return onlyAlfaNumerics(event);" readonly="readonly"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_nombre') != null"><s:property value="getFieldErrors().get('err_nombre')[0]"/><script>document.getElementById('_nombre').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Correo:</li>
						<li class="rformaTexto">
							<input type="text" name="sol.hdr.destinatario.email_cliente" class="campo" maxlength="40" id="_correo" value="${sol.hdr.destinatario.email_cliente}"
							onkeyup="this.value = this.value.toUpperCase();" oninput="myMaxLength(this,40);" onblur="validarPatron(this, 'E');" readonly="readonly"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_correo') != null"><s:property value="getFieldErrors().get('err_correo')[0]"/><script>document.getElementById('_correo').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Tel&eacute;fono:</li>
						<li class="rformaTexto">
							<input type="text" name="sol.hdr.destinatario.tel_cliente" class="campo" maxlength="15" id="_telefono" value="${sol.hdr.destinatario.tel_cliente}"
							onkeypress="return onlyNumbers(event);" onkeyup="numberMobile(event);" oninput="myMaxLength(this,15);" readonly="readonly"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_telefono') != null"><s:property value="getFieldErrors().get('err_telefono')[0]"/><script>document.getElementById('_telefono').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Calle:</li>
						<li class="rformaTexto">
							<input type="text" name="sol.hdr.destinatario.calle_cliente" class="campo" maxlength="90" id="_calle" value="${sol.hdr.destinatario.calle_cliente}"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,90);" onkeypress="return onlyAlfaNumerics(event);" readonly="readonly"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_calle') != null"><s:property value="getFieldErrors().get('err_calle')[0]"/><script>document.getElementById('_calle').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Num exterior:</li>
						<li class="rformaTexto">
							<input type="text" name="sol.hdr.destinatario.num_ext_cliente" class="campo" id="_ext" value="${sol.hdr.destinatario.num_ext_cliente}"
							maxlength="5" onkeyup="this.value = this.value.toUpperCase();" oninput="myMaxLength(this,5);" readonly="readonly"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_ext') != null"><s:property value="getFieldErrors().get('err_ext')[0]"/><script>document.getElementById('_ext').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro">&nbsp;Num interior:</li>
						<li class="rformaTexto">
							<input type="text" name="sol.hdr.destinatario.num_int_cliente" class="campo" maxlength="20" id="_int" value="${sol.hdr.destinatario.num_int_cliente}"
							onkeyup="this.value = this.value.toUpperCase();" oninput="myMaxLength(this,20);" readonly="readonly"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_int') != null"><s:property value="getFieldErrors().get('err_int')[0]"/><script>document.getElementById('_int').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro">&nbsp;Entre calles:</li>
						<li class="rformaTexto">
							<input type="text" name="sol.hdr.destinatario.entre_calles" class="campo" maxlength="40" id="_entre" value="${sol.hdr.destinatario.entre_calles}"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,40);" onkeypress="return onlyAlfaNumerics(event);" readonly="readonly"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_entre') != null"><s:property value="getFieldErrors().get('err_entre')[0]"/><script>document.getElementById('_entre').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Asentamiento:</li>
						<li class="rformaTexto">
							<input type="text" name="sol.hdr.destinatario.colonia_cliente" class="campo" maxlength="60" id="_asentamiento" value="${sol.hdr.destinatario.colonia_cliente}"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,60);" onkeypress="return onlyAlfaNumerics(event);" readonly="readonly"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_asentamiento') != null"><s:property value="getFieldErrors().get('err_asentamiento')[0]"/><script>document.getElementById('_asentamiento').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>CP:</li>
						<li class="rformaTexto">
							<input type="text" name="sol.hdr.destinatario.cp_cliente" class="campo" maxlength="5" id="_cp" value="${sol.hdr.destinatario.cp_cliente}"
							onkeypress="return onlyNumbers(event);" onkeyup="numberMobile(event);" oninput="myMaxLength(this,5);" readonly="readonly"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_cp') != null"><s:property value="getFieldErrors().get('err_cp')[0]"/><script>document.getElementById('_cp').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Municipio:</li>
						<li class="rformaTexto">
							<input type="text" name="sol.hdr.destinatario.delegacion_municipio_cliente" class="campo" maxlength="40" id="_municipio" value="${sol.hdr.destinatario.delegacion_municipio_cliente}"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,40);" onkeypress="return onlyAlfaNumerics(event);" readonly="readonly"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_municipio') != null"><s:property value="getFieldErrors().get('err_municipio')[0]"/><script>document.getElementById('_municipio').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Ciudad:</li>
						<li class="rformaTexto">
							<input type="text" name="sol.hdr.destinatario.ciudad_cliente" class="campo" maxlength="40" id="_ciudad" value="${sol.hdr.destinatario.ciudad_cliente}"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,40);" onkeypress="return onlyAlfaNumerics(event);" readonly="readonly"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_ciudad') != null"><s:property value="getFieldErrors().get('err_ciudad')[0]"/><script>document.getElementById('_ciudad').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Estado:</li>
						<li class="rformaTexto">
							<input type="text" name="sol.hdr.destinatario.estado_cliente" class="campo" maxlength="40" id="_estado" value="${sol.hdr.destinatario.estado_cliente}"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,40);" onkeypress="return onlyAlfaNumerics(event);" readonly="readonly"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_estado') != null"><s:property value="getFieldErrors().get('err_estado')[0]"/><script>document.getElementById('_estado').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Pa&iacute;s:</li>
						<li class="rformaTexto">
							<input type="text" name="sol.hdr.destinatario.pais_cliente" class="campo" maxlength="40" id="_pais" value="${sol.hdr.destinatario.pais_cliente}"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,40);" onkeypress="return onlyAlfaNumerics(event);" readonly="readonly"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_pais') != null"><s:property value="getFieldErrors().get('err_pais')[0]"/><script>document.getElementById('_pais').focus();</script></s:if>
						</li>
					</ul>
					
					<br/>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>LP:</li>
						<li class="rformaTexto">
							<input type="text" name="ar.lp" class="campo" maxlength="10" id="_lp" value="${ar.lp}"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,10);" onkeypress="return onlyAlfaNumerics(event);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_lp') != null"><s:property value="getFieldErrors().get('err_lp')[0]"/><script>document.getElementById('_lp').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Unidad de medida peso:</li>
						<li class="rformaTexto">
							<input type="text" name="ar.unidad_medida_peso" class="campo" maxlength="2" id="_medpeso" value="${ar.unidad_medida_peso}"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,2);" onkeypress="return onlyAlfaNumerics(event);" />
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_medpeso') != null"><s:property value="getFieldErrors().get('err_medpeso')[0]"/><script>document.getElementById('_medpeso').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Unidad de medida long:</li>
						<li class="rformaTexto">
							<input type="text" name="ar.unidad_medida_dimension" class="campo" maxlength="2" id="_meddim" value="${ar.unidad_medida_dimension}"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,2);" onkeypress="return onlyAlfaNumerics(event);" />
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_meddim') != null"><s:property value="getFieldErrors().get('err_meddim')[0]"/><script>document.getElementById('_meddim').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Peso:</li>
						<li class="rformaTexto">
							<input type="text" name="ar.peso" class="campo" maxlength="10" id="_peso" value="${ar.peso}"
							oninput="myMaxLength(this,10);" onblur="validarPatron(this, 'F');" />
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_peso') != null"><s:property value="getFieldErrors().get('err_peso')[0]"/><script>document.getElementById('_peso').focus();</script></s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Largo:</li>
						<li class="rformaTexto">
							<input type="text" name="ar.largo" class="campo" maxlength="10" id="_largo" value="${ar.largo}"
							oninput="myMaxLength(this,10);" onblur="validarPatron(this, 'F');" />
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_largo') != null"><s:property value="getFieldErrors().get('err_largo')[0]"/><script>document.getElementById('_largo').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Ancho:</li>
						<li class="rformaTexto">
							<input type="text" name="ar.ancho" class="campo" maxlength="10" id="_ancho" value="${ar.ancho}"
							oninput="myMaxLength(this,10);" onblur="validarPatron(this, 'F');" />
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_ancho') != null"><s:property value="getFieldErrors().get('err_ancho')[0]"/><script>document.getElementById('_ancho').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Alto:</li>
						<li class="rformaTexto">
							<input type="text" name="ar.alto" class="campo" maxlength="10" id="_alto" value="${ar.alto}"
							oninput="myMaxLength(this,10);" onblur="validarPatron(this, 'F');" />
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_alto') != null"><s:property value="getFieldErrors().get('err_alto')[0]"/><script>document.getElementById('_alto').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro">Precio:</li>
						<li class="rformaTexto">
							<input type="text" name="ar.precio" class="campo" maxlength="10" id="_precio" value="${ar.precio}"
							oninput="myMaxLength(this,10);" onblur="validarPatron(this, 'F');" />
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_precio') != null"><s:property value="getFieldErrors().get('err_precio')[0]"/><script>document.getElementById('_alto').focus();</script></s:if>
						</li>
					</ul>
					
					<br/>
					<style>
						@media screen and (max-device-width: 767px) {
							table#tblArticulosChange td:nth-of-type(1):before { content: "LP"; }
							table#tblArticulosChange td:nth-of-type(2):before { content: "U. Med Peso"; }
							table#tblArticulosChange td:nth-of-type(3):before { content: "U. Med Long"; }
							table#tblArticulosChange td:nth-of-type(4):before { content: "Peso"; }
							table#tblArticulosChange td:nth-of-type(5):before { content: "Largo"; }
							table#tblArticulosChange td:nth-of-type(6):before { content: "Ancho"; }
							table#tblArticulosChange td:nth-of-type(7):before { content: "Alto"; }
							table#tblArticulosChange td:nth-of-type(8):before { content: "Precio"; }
							table#tblArticulosChange td:nth-of-type(9):before { content: "Eliminar"; }
							table#tblArticulosChange td:nth-of-type(10):before { content: "Editar"; }
						}
					</style>
					<s:if test="#attr.SESION_ARTICULOS != null">
						<table id="tblArticulosChange" role="table" class="tablaResp">
							<thead role="rowgroup">
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">LP</th>
									<th role="columnheader">U. Med Peso</th>
									<th role="columnheader">U. Med Long</th>
									<th role="columnheader">Peso</th>
									<th role="columnheader">Largo</th>
									<th role="columnheader">Ancho</th>
									<th role="columnheader">Alto</th>
									<th role="columnheader">Precio</th>
									<th role="columnheader">Eliminar</th>
									<th role="columnheader">Editar</th>
								</tr>
							</thead>
							<tbody role="rowgroup">
								<s:iterator id="artic" value="#attr.SESION_ARTICULOS" status="i">
									<tr role="row" class="renglonRegistro">
										<td role="cell" class="renglonCelda"><s:text name="#artic.lp"/></td>
										<td role="cell" class="renglonCelda"><s:text name="#artic.unidad_medida_peso"/></td>
										<td role="cell" class="renglonCelda"><s:text name="#artic.unidad_medida_dimension"/></td>
										<td role="cell" class="renglonCelda"><s:text name="#artic.peso"/></td>
										<td role="cell" class="renglonCelda"><s:text name="#artic.largo"/></td>
										<td role="cell" class="renglonCelda"><s:text name="#artic.ancho"/></td>
										<td role="cell" class="renglonCelda"><s:text name="#artic.alto"/></td>
										<td role="cell" class="renglonCelda"><s:text name="#artic.precio"/></td>
										<td role="cell" class="renglonCelda"><input type="button" value="Eliminar" class="botonGris03DescargaM" onclick="eliminar('${artic.lp}');"/></td>
										<td role="cell" class="renglonCelda"><input type="button" value="Editar" class="botonRosaM" onclick="editar('${artic.lp}');"/></td>
									</tr>
								</s:iterator>
							</tbody>
						</table>
					</s:if>
					
				</div>
				<br/>
			</div>
			
			
			<br/>
			
			<div class="secBotones">
				<s:if test="privAll==true || privCreate==true">
					<button class="botonRosaM" id="benviar"  type="button" onclick="guardaGuia();" >Generar</button>
					<button class="botonGris03DescargaM" id="bcancelar" type="button" onclick="anular();">Anular</button>
					<button class="botonRosaM" id="bagregar" type="button" onclick="agregar();">Guardar LP</button>
				</s:if>
			</div>
	</div>
	</s:form>
	<script type="text/javascript">
		setup();
	</script>
</body>
</html>
