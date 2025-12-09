<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="s" uri="/struts-tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<meta http-equiv="Expires" content="never">
<meta http-equiv="CACHE-CONTROL" content="Private">
<title>4PL Liverpool</title>
<!-- Cargamos Jquery desde su directorio CDN -->
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/styles.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/basicos.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/movil.css"
	media="(max-device-width:767px)">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/desktop.css"
	media="(min-device-width:768px)">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/fonts.css">

<meta name="viewport"
	content="width=device-width, initial-scale=1.0,user-scalable=no">
<script type="text/javascript"
	src="${pageContext.request.contextPath}/js/util.js"></script>
<script type="text/javascript"
	src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>
<script type="text/javascript"
	src="${pageContext.request.contextPath}/js/BrowserPrint-2.0.0.75.min.js"></script>
<script type="text/javascript"
	src="${pageContext.request.contextPath}/js/printZPL.js"></script>
<script type="text/javascript">
	    $(window).load(function() {
	        $(".loader").fadeOut("slow");
	    });
	</script>
<script type="text/javascript">
	function agregar() {
		  const cantidad = parseInt(document.getElementById('lpCounter').value, 10) || 1;
		  const form = document.getElementById('guia');

		  // Agrega campo oculto con cantidadLP al formulario
		  let cantidadInput = document.createElement("input");
		  cantidadInput.setAttribute("type", "hidden");
		  cantidadInput.setAttribute("name", "cantidadLP");
		  cantidadInput.setAttribute("value", cantidad.toString());
		  form.appendChild(cantidadInput);

		  $(".loader").fadeIn();
		  form.action = "${pageContext.request.contextPath}/Guia/guia-agregaArticuloFFC.action";
		  form.submit();
		}

		function eliminar(lp){
			$(".loader").fadeIn();
			document.getElementById('_lp').value = lp;
			document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-eliminaArticuloFFC.action";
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
			document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-initGuiaFormaFFC.action";
    		document.getElementById('guia').submit();
		}
		function consultaTrazabilidadFFC(){
            try{document.getElementById('_milista').focus();}catch(err){}
			$(".loader").fadeIn();
			document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-consultaTrazabilidadFFC.action";
    		document.getElementById('guia').submit();
		}
		function obtenerCentros3PL(){
			$(".loader").fadeIn();
			document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-obtenerCentros3PL.action?regreso=formaGuiaFFC";
			document.getElementById('guia').submit();
		}
	
			
		function mostrarCentrosFulfillment(p) {
	        element = document.getElementById("_milistafulfillment");
	        check = document.getElementById("mostrar_centro_full");
	        if (check.checked) {
	            element.style.display='block';
	        }
	        else {
	            element.style.display='none';
	        }
	    }
		
		function consultaCentroFullfilmentFFC(){
			$(".loader").fadeIn();
			document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-centroInitGetFFC.action";
    		document.getElementById('guia').submit();
            element.style.display='block';
		}

		function consultaCentroDestino(){
			$(".loader").fadeIn();
			document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-getCentroDestino.action";
    		document.getElementById('guia').submit();
            element.style.display='block';
		}

		function consultaArticulosFFC(){
			$(".loader").fadeIn();
			document.getElementById('guia').action = "${pageContext.request.contextPath}/Guia/guia-consultaArticulosFFC.action";
    		document.getElementById('guia').submit();
            element.style.display='block';
		}

  const MIN_LP = 1;
  const MAX_LP = 50;

  window.addEventListener("DOMContentLoaded", () => {
    const decreaseBtn = document.getElementById("decreaseBtn");
    const increaseBtn = document.getElementById("increaseBtn");
    const counterInput = document.getElementById("lpCounter");

    if (counterInput) {
        counterInput.value = "1";
        decreaseBtn.disabled = true;
        increaseBtn.disabled = false;
      }

    function updateButtons(count) {
      decreaseBtn.disabled = count <= MIN_LP;
      increaseBtn.disabled = count >= MAX_LP;
    }

    decreaseBtn.addEventListener("click", () => {
      let count = parseInt(counterInput.value, 10);
      if (count > MIN_LP) {
        counterInput.value = --count;
        updateButtons(count);
      }
    });

    increaseBtn.addEventListener("click", () => {
      let count = parseInt(counterInput.value, 10);
      if (count < MAX_LP) {
        counterInput.value = ++count;
        updateButtons(count);
      }
    });

    updateButtons(parseInt(counterInput.value, 10));
  });

  function habilitarCampos(index) {
    document.querySelectorAll(".inputTablaMedida").forEach(campo => campo.setAttribute("readonly", true));
    document.querySelectorAll("[id^='btnGuardar_']").forEach(btn => btn.style.display = "none");
    document.querySelectorAll("[id^='btnCancelar_']").forEach(btn => btn.style.display = "none");
    document.querySelectorAll("[id^='btnEditar_']").forEach(btn => btn.style.display = "inline-block");

    const campos = ["peso_", "largo_", "ancho_", "alto_"];
    campos.forEach(id => {
      const input = document.getElementById(id + index);
      if (input) input.removeAttribute("readonly");
    });

    document.getElementById("btnEditar_" + index).style.display = "none";
    document.getElementById("btnGuardar_" + index).style.display = "inline-block";
    document.getElementById("btnCancelar_" + index).style.display = "inline-block";
  }

  function cancelarEdicion(index) {
    const campos = ["peso_", "largo_", "ancho_", "alto_"];
    campos.forEach(id => {
      const input = document.getElementById(id + index);
      if (input) input.setAttribute("readonly", true);
    });

    document.getElementById("btnGuardar_" + index).style.display = "none";
    document.getElementById("btnCancelar_" + index).style.display = "none";
    document.getElementById("btnEditar_" + index).style.display = "inline-block";
  }

  function guardarEdicion(index) {
    const peso = document.getElementById("peso_" + index).value;
    const largo = document.getElementById("largo_" + index).value;
    const ancho = document.getElementById("ancho_" + index).value;
    const alto = document.getElementById("alto_" + index).value;

    console.log("Guardando fila " + index, { peso, largo, ancho, alto });

    cancelarEdicion(index);


  }



  
</script>

<style>
.inputTablaMedida {
	width: 60px;
	height: 28px;
	font-size: 14px;
	text-align: center;
	background-color: #f0f0f0;
	border: 1px solid #ccc;
}

.inputTablaMedida:read-only {
	background-color: #e5e5e5;
	color: #777;
}
</style>



</head>
<body>
	<div class="loader"></div>
	<%@include file="/jsp/menu.jsp"%>

	<s:form name="guia" id="guia" action="guia-guardaGuiaFFC"
		namespace="/Guia" method="post" onsubmit="showLoader();">
		<!--section id="content" -->
		<s:hidden name="solContra.empresa"></s:hidden>
		<s:hidden name="solContra.centroOrigen"></s:hidden>
		<s:hidden name="solContra.plId"></s:hidden>
		<s:hidden name="sol.hdr.remitente.centro_destino"></s:hidden>
		<s:hidden name="solContra.guiaId"></s:hidden>
		<select id="selected_device" onchange=onDeviceSelected(this);
			style="display: none;"></select>
		<div class="area">

			<!-- titulo desktop -->
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>Gu&iacute;as
					<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Generar FFC</li>
				</ul>
			</div>
				<div class="botonGris02M">Generaci&oacute;n de Gu&iacute;as</div>
			<!-- notificaciones -->
			<s:if test="getFieldErrors().get('errors') != null">
				<div class="cuadroRojo" id="mi_msj_err">
					<p>
						<s:text name="getFieldErrors().get('errors')"></s:text>
					</p>
					<img
						src="${pageContext.request.contextPath}/img/liv-close-rojoM.png"
						onclick="cerrar('mi_msj_err');">
				</div>
			</s:if>
			<s:if test="getFieldErrors().get('ok') != null">
				<div class="cuadroVerde" id="mi_msj_ok">
					<p>
						<s:text name="getFieldErrors().get('ok')"></s:text>
					</p>
					<img
						src="${pageContext.request.contextPath}/img/liv-close-verdeM.png"
						onclick="cerrar('mi_msj_ok');">
				</div>
			</s:if>
			<s:if test="getFieldErrors().get('warning') != null">
				<div class="cuadroAmarillo" id="mi_msj_war">
					<p>
						<s:text name="getFieldErrors().get('warning')"></s:text>
					</p>
					<img
						src="${pageContext.request.contextPath}/img/liv-close-amaM.png"
						onclick="cerrar('mi_msj_war');">
				</div>
			</s:if>

			<div class="area2">
					<div class="botonGris02">Generaci&oacute;n de Gu&iacute;as</div>
				<div class="obliga">
					<span>* Datos obligatorios</span>
				</div>

				<div class="fondoForm">
					<br />
					<s:set var="primerEntrega" value="listEntrega[0]" />
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Tipo
							Gu&iacute;a:</li>
						<li class="rformaTexto"><span class="campo"> <s:property
									value="#primerEntrega.value" />
						</span> <input type="hidden" name="sol.tipoEntrega"
							value="<s:property value="#primerEntrega.id" />" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_tipoEntrega') != null">
								<s:property value="getFieldErrors().get('err_tipoEntrega')[0]" />
							</s:if></li>
					</ul>

					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Remisi&oacute;n:</li>
						<li class="rformaTexto"><s:if
								test="sol.guiaid != null && !sol.guiaid.equals(\"\")">
								<input type="text" name="sol.hdr.remitente.remision"
									class="campo" id="_remision"
									value="${sol.hdr.remitente.remision}" maxlength="10"
									oninput="myMaxLength(this,10);" />
							</s:if> <s:else>
								<input type="text" name="sol.hdr.remitente.remision"
									class="campo" id="_remision"
									value="${sol.hdr.remitente.remision}" maxlength="10"
									onkeypress="return onlyNumbers(event);"
									onkeyup="numberMobile(event);" oninput="myMaxLength(this,10);"
									onblur="consultaTrazabilidadFFC();" />
							</s:else></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_remision') != null">
								<s:property value="getFieldErrors().get('err_remision')[0]" />
								<script>
								document.getElementById('_remision').focus();
							</script>
							</s:if></li>
					</ul>

					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>No. manifiesto:</li>
						<li class="rformaTexto"><input type="text"
							name="sol.hdr.remitente.referencia" class="campo"
							id="_referencia" value="${sol.hdr.remitente.referencia}"
							maxlength="20"
							onkeypress="return onlyAlfaNumericsAndMiddleDash(event);"
							onkeyup="alfaNumsMobileMiddleDash(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,20);" onblur="consultaArticulosFFC();" />
						</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_referencia') != null">
								<s:property value="getFieldErrors().get('err_referencia')[0]" />
								<script>document.getElementById('_referencia').focus();</script>
							</s:if></li>
					</ul>

					<s:if test="isAdmin()">
						<ul class="renglonForma">
							<li class="lt14ngro">Empresa:</li>
							<li class="rformaTexto"><s:select name="empresa"
									id="empresaID" cssClass="campo" headerValue="-- SELECCIONA --"
									list="#session.SESION_EMPRESAS" listKey="empresaId"
									listValue="empresaNom" headerKey=""
									onchange="obtenerCentros3PL();" /></li>
							<li class="lt13rojo"><s:if
									test="getFieldErrors().get('err_empresaID') != null">
									<s:property value="getFieldErrors().get('err_empresaID')[0]" />
									<script>document.getElementById('empresaID').focus();</script>
								</s:if></li>
						</ul>
					</s:if>

					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Centro:</li>
						<li class="rformaTexto"><input type="text" id="_milista"
							class="campo" name="sol.hdr.remitente.idcompuesto"
							autocomplete="off" value="${sol.hdr.remitente.idcompuesto}"
							list="_centros" placeholder="-- SELECCIONA --"> <datalist
								id="_centros">
								<s:iterator id="lcen" value="#session.SESION_CENTROS" status="i">
									<option value="<s:text name="#lcen.centroNombre"/>">
								</s:iterator>
							</datalist></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_centro') != null">
								<s:property value="getFieldErrors().get('err_centro')[0]" />
							</s:if></li>
					</ul>

					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Centro Destino:</li>
						<s:if test="bandeCentrofull == true">
							<li class="rformaTexto"><input type="checkbox"
								onchange="javascript:mostrarCentrosFulfillment('P');"
								id="mostrar_centro_full" checked="true" /> <input type="text"
								id="_milistafulfillment" class="campo"
								name="sol.hdr.remitente.idcompuestofulfillment"
								autocomplete="off"
								value="${sol.hdr.remitente.idcompuestofulfillment}"
								list="_centrosfull" placeholder="-- SELECCIONA --"
								style="display: block" onblur="consultaCentroFullfilmentFFC();">

								<datalist id="_centrosfull">
									<s:iterator id="lcenfl"
										value="#session.SESION_CENTROS_FULFILLMENT" status="i">
										<option value="<s:text name="#lcenfl.centroNombre"/>">
									</s:iterator>
								</datalist></li>
						</s:if>
						<s:else>
							<li class="rformaTexto"><input type="checkbox"
								onchange="javascript:mostrarCentrosFulfillment('P');"
								id="mostrar_centro_full" /> <input type="text"
								id="_milistafulfillment" class="campo"
								name="sol.hdr.remitente.idcompuestofulfillment"
								autocomplete="off"
								value="${sol.hdr.remitente.idcompuestofulfillment}"
								list="_centrosfull" placeholder="-- SELECCIONA --"
								style="display: none" onblur="consultaCentroFullfilmentFFC();">

								<datalist id="_centrosfull">
									<s:iterator id="lcenfl"
										value="#session.SESION_CENTROS_FULFILLMENT" status="i">
										<option value="<s:text name="#lcenfl.centroNombre"/>">
									</s:iterator>
								</datalist></li>
						</s:else>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_centroful') != null">
								<s:property value="getFieldErrors().get('err_centroful')[0]" />
							</s:if></li>
					</ul>

					<s:if test="solContra.empresa == '00112'">
						<ul class="renglonForma">
							<li class="lt14ngro">Centro Destino SBB:</li>
							<li class="rformaTexto"><input type="text"
								id="dlCentroDestSBB" class="campo"
								name="solContra.centroDestino" autocomplete="off"
								value="${solContra.centroDestino}" list="centrosSBB"
								placeholder="-- SELECCIONA --" style="display: block"
								onblur="consultaCentroDestino();"> <datalist
									id="centrosSBB">
									<s:iterator id="cen" value="#session.SESION_CENTROS_SBB">
										<option value="<s:text name="#cen.idcompuesto"/>"><s:text
												name="#cen.centroNombre" /></option>
									</s:iterator>
								</datalist></li>
						</ul>
					</s:if>

					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Destinatario:</li>
						<li class="rformaTexto"><input type="text"
							name="sol.hdr.destinatario.nombre_cliente" class="campo"
							maxlength="40" id="_nombre"
							value="${sol.hdr.destinatario.nombre_cliente }"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_nombre') != null">
								<s:property value="getFieldErrors().get('err_nombre')[0]" />
								<script>document.getElementById('_nombre').focus();</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Correo:</li>
						<li class="rformaTexto"><input type="text"
							name="sol.hdr.destinatario.email_cliente" class="campo"
							maxlength="40" id="_correo"
							value="${sol.hdr.destinatario.email_cliente}"
							onkeyup="this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);"
							onblur="validarPatron(this, 'E');" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_correo') != null">
								<s:property value="getFieldErrors().get('err_correo')[0]" />
								<script>document.getElementById('_correo').focus();</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Tel&eacute;fono:</li>
						<li class="rformaTexto"><input type="text"
							name="sol.hdr.destinatario.tel_cliente" class="campo"
							maxlength="15" id="_telefono"
							value="${sol.hdr.destinatario.tel_cliente}"
							onkeypress="return onlyNumbers(event);"
							onkeyup="numberMobile(event);" oninput="myMaxLength(this,15);" />
						</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_telefono') != null">
								<s:property value="getFieldErrors().get('err_telefono')[0]" />
								<script>document.getElementById('_telefono').focus();</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Calle:</li>
						<li class="rformaTexto"><input type="text"
							name="sol.hdr.destinatario.calle_cliente" class="campo"
							maxlength="90" id="_calle"
							value="${sol.hdr.destinatario.calle_cliente}"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,90);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_calle') != null">
								<s:property value="getFieldErrors().get('err_calle')[0]" />
								<script>document.getElementById('_calle').focus();</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Num
							exterior:</li>
						<li class="rformaTexto"><input type="text"
							name="sol.hdr.destinatario.num_ext_cliente" class="campo"
							id="_ext" value="${sol.hdr.destinatario.num_ext_cliente}"
							maxlength="5" onkeyup="this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,5);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_ext') != null">
								<s:property value="getFieldErrors().get('err_ext')[0]" />
								<script>document.getElementById('_ext').focus();</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro">&nbsp;Num interior:</li>
						<li class="rformaTexto"><input type="text"
							name="sol.hdr.destinatario.num_int_cliente" class="campo"
							maxlength="20" id="_int"
							value="${sol.hdr.destinatario.num_int_cliente}"
							onkeyup="this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,20);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_int') != null">
								<s:property value="getFieldErrors().get('err_int')[0]" />
								<script>document.getElementById('_int').focus();</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro">&nbsp;Entre calles:</li>
						<li class="rformaTexto"><input type="text"
							name="sol.hdr.destinatario.entre_calles" class="campo"
							maxlength="40" id="_entre"
							value="${sol.hdr.destinatario.entre_calles}"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_entre') != null">
								<s:property value="getFieldErrors().get('err_entre')[0]" />
								<script>document.getElementById('_entre').focus();</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Asentamiento:</li>
						<li class="rformaTexto"><input type="text"
							name="sol.hdr.destinatario.colonia_cliente" class="campo"
							maxlength="60" id="_asentamiento"
							value="${sol.hdr.destinatario.colonia_cliente}"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,60);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_asentamiento') != null">
								<s:property value="getFieldErrors().get('err_asentamiento')[0]" />
								<script>document.getElementById('_asentamiento').focus();</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>CP:</li>
						<li class="rformaTexto"><input type="text"
							name="sol.hdr.destinatario.cp_cliente" class="campo"
							maxlength="5" id="_cp" value="${sol.hdr.destinatario.cp_cliente}"
							onkeypress="return onlyNumbers(event);"
							onkeyup="numberMobile(event);" oninput="myMaxLength(this,5);" />
						</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_cp') != null">
								<s:property value="getFieldErrors().get('err_cp')[0]" />
								<script>document.getElementById('_cp').focus();</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Municipio:</li>
						<li class="rformaTexto"><input type="text"
							name="sol.hdr.destinatario.delegacion_municipio_cliente"
							class="campo" maxlength="40" id="_municipio"
							value="${sol.hdr.destinatario.delegacion_municipio_cliente}"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_municipio') != null">
								<s:property value="getFieldErrors().get('err_municipio')[0]" />
								<script>document.getElementById('_municipio').focus();</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Ciudad:</li>
						<li class="rformaTexto"><input type="text"
							name="sol.hdr.destinatario.ciudad_cliente" class="campo"
							maxlength="40" id="_ciudad"
							value="${sol.hdr.destinatario.ciudad_cliente}"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_ciudad') != null">
								<s:property value="getFieldErrors().get('err_ciudad')[0]" />
								<script>document.getElementById('_ciudad').focus();</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Estado:</li>
						<li class="rformaTexto"><input type="text"
							name="sol.hdr.destinatario.estado_cliente" class="campo"
							maxlength="40" id="_estado"
							value="${sol.hdr.destinatario.estado_cliente}"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_estado') != null">
								<s:property value="getFieldErrors().get('err_estado')[0]" />
								<script>document.getElementById('_estado').focus();</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Pa&iacute;s:</li>
						<li class="rformaTexto"><input type="text"
							name="sol.hdr.destinatario.pais_cliente" class="campo"
							maxlength="40" id="_pais"
							value="${sol.hdr.destinatario.pais_cliente}"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_pais') != null">
								<s:property value="getFieldErrors().get('err_pais')[0]" />
								<script>document.getElementById('_pais').focus();</script>
							</s:if></li>
					</ul>
					<br />
						<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>LP:</li>

							<li class="rformaTexto">
								<div style="display: flex; align-items: center; gap: 6px;">
									<input type="text" name="ar.lp" class="campo" maxlength="10"
										id="_lp" value="${ar.lp}" readonly
										style="background-color: #f0f0f0; color: #000;" />
									<button type="button" id="decreaseBtn"
										style="width: 30px; height: 28px; font-size: 20px;">-</button>
									<input type="text" id="lpCounter" value="1"
										style="width: 50px; text-align: center; height: 28px; font-size: 16px;" />
									<button type="button" id="increaseBtn"
										style="width: 30px; height: 28px; font-size: 20px;">+</button>
								</div> <span style="font-size: 12px; color: gray;">* El LP se
									generará automáticamente</span>
							</li>
							<li class="lt13rojo">
							  <s:if test="getFieldErrors().get('errors') != null">
							    <script>
							      window.onload = function () {
							        const lpCounter = document.getElementById("lpCounter");
							        const increaseBtn = document.getElementById("increaseBtn");
							        const decreaseBtn = document.getElementById("decreaseBtn");

							        if (lpCounter) lpCounter.readOnly = true;
							        if (increaseBtn) increaseBtn.disabled = true;
							        if (decreaseBtn) decreaseBtn.disabled = true;
							      };
							    </script>
							  </s:if>
							</li>
						</ul>
						<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Unidad
								de medida peso:</li>
							<li class="rformaTexto"><input type="text"
								name="ar.unidad_medida_peso" class="campo" maxlength="2"
								id="_medpeso" value="${ar.unidad_medida_peso}"
								onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
								oninput="myMaxLength(this,2);"
								onkeypress="return onlyAlfaNumerics(event);" readOnly /></li>
							<li class="lt13rojo"><s:if
									test="getFieldErrors().get('err_medpeso') != null">
									<s:property value="getFieldErrors().get('err_medpeso')[0]" />
									<script>document.getElementById('_medpeso').focus();</script>
								</s:if></li>
						</ul>
						<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Unidad
								de medida long:</li>
							<li class="rformaTexto"><input type="text"
								name="ar.unidad_medida_dimension" class="campo" maxlength="2"
								id="_meddim" value="${ar.unidad_medida_dimension}"
								onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
								oninput="myMaxLength(this,2);"
								onkeypress="return onlyAlfaNumerics(event);" readOnly /></li>
							<li class="lt13rojo"><s:if
									test="getFieldErrors().get('err_meddim') != null">
									<s:property value="getFieldErrors().get('err_meddim')[0]" />
									<script>document.getElementById('_meddim').focus();</script>
								</s:if></li>
						</ul>
						<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Peso:</li>
							<li class="rformaTexto"><input type="text" name="ar.peso"
								class="campo" maxlength="10" id="_peso" value="${ar.peso}"
								oninput="myMaxLength(this,10);"
								onblur="validarPatron(this, 'F');" readOnly /></li>
							<li class="lt13rojo"><s:if
									test="getFieldErrors().get('err_peso') != null">
									<s:property value="getFieldErrors().get('err_peso')[0]" />
									<script>document.getElementById('_peso').focus();</script>
								</s:if></li>
						</ul>

						<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Largo:</li>
							<li class="rformaTexto"><input type="text" name="ar.largo"
								class="campo" maxlength="10" id="_largo" value="${ar.largo}"
								oninput="myMaxLength(this,10);"
								onblur="validarPatron(this, 'F');" readOnly /></li>
							<li class="lt13rojo"><s:if
									test="getFieldErrors().get('err_largo') != null">
									<s:property value="getFieldErrors().get('err_largo')[0]" />
									<script>document.getElementById('_largo').focus();</script>
								</s:if></li>
						</ul>
						<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Ancho:</li>
							<li class="rformaTexto"><input type="text" name="ar.ancho"
								class="campo" maxlength="10" id="_ancho" value="${ar.ancho}"
								oninput="myMaxLength(this,10);"
								onblur="validarPatron(this, 'F');" readOnly /></li>
							<li class="lt13rojo"><s:if
									test="getFieldErrors().get('err_ancho') != null">
									<s:property value="getFieldErrors().get('err_ancho')[0]" />
									<script>document.getElementById('_ancho').focus();</script>
								</s:if></li>
						</ul>
						<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Alto:</li>
							<li class="rformaTexto"><input type="text" name="ar.alto"
								class="campo" maxlength="10" id="_alto" value="${ar.alto}"
								oninput="myMaxLength(this,10);"
								onblur="validarPatron(this, 'F');" readOnly /></li>
							<li class="lt13rojo"><s:if
									test="getFieldErrors().get('err_alto') != null">
									<s:property value="getFieldErrors().get('err_alto')[0]" />
									<script>document.getElementById('_alto').focus();</script>
								</s:if></li>
						</ul>

						<br />
						<style>
@media screen and (max-device-width: 767px) {
	table#tblArticulosChange td:nth-of-type(1):before {
		content: "LP";
	}
	table#tblArticulosChange td:nth-of-type(2):before {
		content: "U. Med Peso";
	}
	table#tblArticulosChange td:nth-of-type(3):before {
		content: "U. Med Long";
	}
	table#tblArticulosChange td:nth-of-type(4):before {
		content: "Peso";
	}
	table#tblArticulosChange td:nth-of-type(5):before {
		content: "Largo";
	}
	table#tblArticulosChange td:nth-of-type(6):before {
		content: "Ancho";
	}
	table#tblArticulosChange td:nth-of-type(7):before {
		content: "Alto";
	}
	table#tblArticulosChange td:nth-of-type(8):before {
		content: "Eliminar";
	}
	table#tblArticulosChange td:nth-of-type(8):before {
		content: "Editar";
	}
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
									<th role="columnheader">Eliminar</th>
									<s:if test="#attr.SESION_ARTICULOS.size > 1">
										<th role="columnheader">Editar</th>
									</s:if>
								</tr>
							</thead>
							<tbody role="rowgroup">
								<s:iterator value="#attr.SESION_ARTICULOS" status="i"
									var="artic">
									<tr role="row" class="renglonRegistro">
										<td><s:property value="lp" /> <input type="hidden"
											name="articulos[<s:property value='#i.index'/>].lp"
											value="<s:property value='lp'/>" /></td>

										<td><s:property value="unidad_medida_peso" /> <input
											type="hidden"
											name="articulos[<s:property value='#i.index'/>].unidad_medida_peso"
											value="<s:property value='unidad_medida_peso'/>" /></td>

										<td><s:property value="unidad_medida_dimension" /> <input
											type="hidden"
											name="articulos[<s:property value='#i.index'/>].unidad_medida_dimension"
											value="<s:property value='unidad_medida_dimension'/>" /></td>
											
										<td><input type="text"
											id="peso_<s:property value='#i.index'/>"
											class="inputTablaMedida" readonly
											name="articulos[<s:property value='#i.index'/>].peso"
											value="<s:property value='peso'/>" inputmode="numeric"
											pattern="[0-9]+"
											oninput="this.value = this.value.replace(/[^0-9]/g, '').slice(0, 2)" />
										</td>
										<td><input type="text"
											id="largo_<s:property value='#i.index'/>"
											class="inputTablaMedida" readonly
											name="articulos[<s:property value='#i.index'/>].largo"
											value="<s:property value='largo'/>" inputmode="numeric"
											pattern="[0-9]+"
											oninput="this.value = this.value.replace(/[^0-9]/g, '').slice(0, 2)" />
										</td>
										<td><input type="text"
											id="ancho_<s:property value='#i.index'/>"
											class="inputTablaMedida" readonly
											name="articulos[<s:property value='#i.index'/>].ancho"
											value="<s:property value='ancho'/>" inputmode="numeric"
											pattern="[0-9]+"
											oninput="this.value = this.value.replace(/[^0-9]/g, '').slice(0, 2)" />
										</td>
										<td><input type="text"
											id="alto_<s:property value='#i.index'/>"
											class="inputTablaMedida" readonly
											name="articulos[<s:property value='#i.index'/>].alto"
											value="<s:property value='alto'/>" inputmode="numeric"
											pattern="[0-9]+"
											oninput="this.value = this.value.replace(/[^0-9]/g, '').slice(0, 2)" />
										</td>

										<td><s:if test="#attr.SESION_ARTICULOS.size == 1 || #i.index == 0">
												<input type="button" value="Eliminar" class="botonGris03DescargaM" disabled />
											</s:if> 
											<s:else>
												<input type="button" value="Eliminar" class="botonGris03DescargaM"
													onclick="eliminar('<s:property value='lp'/>');" />
											</s:else></td>

										<s:if test="#attr.SESION_ARTICULOS.size > 1">
											<td>
												<div
													style="display: flex; flex-direction: column; gap: 4px;">
													<input type="button" value="Editar"
														class="botonGris03DescargaM"
														id="btnEditar_<s:property value='#i.index'/>"
														onclick="habilitarCampos(<s:property value='#i.index'/>);" />
													<input type="button" value="Guardar"
														class="botonGris03DescargaM"
														id="btnGuardar_<s:property value='#i.index'/>"
														onclick="guardarEdicion(<s:property value='#i.index'/>);"
														style="display: none;" /> <input type="button"
														value="Cancelar" class="botonGris03DescargaM"
														id="btnCancelar_<s:property value='#i.index'/>"
														onclick="cancelarEdicion(<s:property value='#i.index'/>);"
														style="display: none;" />
												</div>
											</td>
										</s:if>
									</tr>
								</s:iterator>
							</tbody>
						</table>
					</s:if>


				</div>
				<br />
			</div>


			<br />

			<div class="secBotones">
				<s:if test="sol.guiaid != null && !sol.guiaid.equals(\"\")">
					<s:if test="sol.estatus == null && (imprimeIntentos==true)">
						<s:if test="privAll==true || privRead==true">
							<s:if test="sol.pl3.boce==true">
								<input type="button" value="Imprimir" class="botonRosaM"
									id="btn_<s:text name="#guiaRow.guiaID"/>"
									onclick="transformaB64toPDF2('${sol.etiqueta}','frm_${sol.guiaid}','text/plain');" />
							</s:if>
							<s:else>
								<s:if test="sol.pl3.ups==true">
									<input type="button" value="Imprimir" class="botonRosaM"
										id="btn_<s:text name="#guiaRow.guiaID"/>"
										onclick="transformaB64toPDF('${sol.etiqueta}', 'frm_${sol.guiaid}', 'image/gif');" />
								</s:if>
								<s:else>
									<input type="button" value="Imprimir" class="botonRosaM"
										id="btn_<s:text name="#guiaRow.guiaID"/>"
										onclick="transformaB64toPDF('${sol.etiqueta}', 'frm_${sol.guiaid}', 'application/pdf');" />
								</s:else>
							</s:else>
							<iframe id="frm_${sol.guiaid}" style="display: none;"></iframe>
						</s:if>
					</s:if>
					<button class="botonGris03RegresaM" id="bregresar" type="button"
						onclick="regresar();">Regresar</button>

					<script>
						bloquearObjetos();
						function bloquearObjetos() {
							document.getElementById("_pl3id").disabled = true;
							document.getElementById("_remision").readOnly = true;
							document.getElementById("_referencia").readOnly = true;
							//document.getElementById("_centro").disabled = true;
							document.getElementById("_nombre").readOnly = true;
							document.getElementById("_correo").readOnly = true;
							document.getElementById("_telefono").readOnly = true;
							document.getElementById("_calle").readOnly = true;
							document.getElementById("_ext").readOnly = true;
							document.getElementById("_int").readOnly = true;
							document.getElementById("_entre").readOnly = true;
							document.getElementById("_asentamiento").readOnly = true;
							document.getElementById("_cp").readOnly = true;
							document.getElementById("_municipio").readOnly = true;
							document.getElementById("_ciudad").readOnly = true;
							document.getElementById("_estado").readOnly = true;
							document.getElementById("_pais").readOnly = true;
						}
					</script>

				</s:if>
				<s:else>
					<s:if test="privAll==true || privCreate==true">
						<button class="botonRosaM" id="benviar" onclick="enviar();">Generar</button>
						<button class="botonGris03DescargaM" id="bcancelar" type="button"
							onclick="anular();">Anular</button>
						<button class="botonRosaM" id="bagregar" onclick="agregar();">Agregar
							LP</button>
					</s:if>
				</s:else>
			</div>
		</div>
	</s:form>
	<script type="text/javascript">
		setup();
	</script>
</body>
</html>