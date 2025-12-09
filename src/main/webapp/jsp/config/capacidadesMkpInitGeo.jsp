<%@ taglib prefix="s" uri="/struts-tags"%>
<!DOCTYPE html>
<html lang="es">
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

<script type="text/javascript">

var hubId='';
	$(window).load(function() {
		$(".loader").fadeOut("slow");
	});	

	function selectedValue(sel) {
		hubId = sel.options[sel.selectedIndex].value;
		console.log(sel.options[sel.selectedIndex].text);
		document.getElementById('hdhubid').value = hubId;
	}

	function selectPriority(sel) {
        priority = sel.options[sel.selectedIndex].value;
        console.log(sel.options[sel.selectedIndex].text);
        document.getElementById('_3PLPriority').value = priority;
    }
	
	function hiddenLoader(){
		$(".loader").fadeOut("slow");
	}
	function getCentros() {
		$(".loader").fadeIn();
		document.getElementById('form_capac').action = 'capacgeomkp-getCapacidadCentro.action';
		document.getElementById('form_capac').submit();
		
	}
	function showCapacidadesGeoEventos() {
        $(".loader").fadeIn();
        document.getElementById('form_capac').action = 'capacgeomkp-showCapacidadesGeoEventos.action';
        document.getElementById('form_capac').submit();
        document.getElementById('form_capac').action = 'capacgeomkp-guardaCapacidades.action';
    }
	function loadIdCom(){
		document.getElementById('_compuesto').value = document.getElementById('_milista').value;
	}
	function operacion(op,pl3,anterior) {
	
		if (op == 'A') {
			console.log('3pl = ' + pl3);
			console.log('hub id anterior: ' + anterior);
			

			if(anterior != '' || anterior != null){
				if(anterior === 'undefined'){
					anterior='';
				}
				
				document.getElementById('hdhubidanterior').value = anterior;

			}
			
			$(".loader").fadeIn();
			
			document.getElementById('hd3pl').value = pl3;					
			
			document.getElementById('form_capac').action = 'capacgeomkp-addHub.action';
			document.getElementById('form_capac').submit();

		}
	}

    function actualizarPrioridad(_3pl) {
    	$(".loader").fadeIn();
        
        var row = document.getElementById(_3pl+'-priority');
        var sel = row.getElementsByTagName('select')[0];
    	priority = sel.options[sel.selectedIndex].value;
        document.getElementById('_3PLPriority').value = priority;
        
    	document.getElementById('hd3pl').value = _3pl;
        document.getElementById('form_capac').action = 'capacgeomkp-updatePriority.action';
        document.getElementById('form_capac').submit();
        document.getElementById('form_capac').action = 'capacgeomkp-getCapacidadCentro.action';
    }
</script>

<style>
@media screen and (max-device-width: 767px) {
	td:nth-of-type(1):before {
		content: "3PL";
	}
	td:nth-of-type(2):before {
		content: "Cap. Estandar";
	}
	td:nth-of-type(3):before {
		content: "Cap. Semanal";
	}
	td:nth-of-type(4):before {
		content: "Eliminar";
	}
}
</style>

</head>
<body>
	<div class="loader"></div>
	<%@include file="/jsp/menu.jsp"%>

	<div class="area">
		
		<!-- titulo desktop -->
		<div class="lt11grisD">
			<ul class="tituloDesktop">
				<li>Configurar
				<li>
				<li>&nbsp;&gt;&nbsp;</li>
				<li class="tituloDesktopRosa">Capacidades MKP Geo</li>
			</ul>
		</div>

		<div class="botonGris02M">Configuraci&oacute;n de Capacidades MKP Geolocalizados</div>

		<!-- notificaciones -->
		<s:if test="getFieldErrors().get('OK') != null">
			<div class="cuadroVerde" id="mi_msj_ok">
				<p>
					<s:text name="getFieldErrors().get('OK')">
					</s:text>
				</p>
				<img
					src="${pageContext.request.contextPath}/img/liv-close-verdeM.png"
					onclick="cerrar('mi_msj_ok');">
			</div>
		</s:if>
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
		<s:if test="getFieldErrors().get('warning') != null">
			<div class="cuadroAmarillo" id="mi_msj_war">
				<p>
					<s:text name="getFieldErrors().get('warning')"></s:text>
				</p>
				<img src="${pageContext.request.contextPath}/img/liv-close-amaM.png"
					onclick="cerrar('mi_msj_war');">
			</div>
		</s:if>
        <s:if test="getFieldErrors().get('OK-DUMMY') != null">
            <div class="cuadroMorado" id="mi_msj_war">
                <p>
                    <s:text name="getFieldErrors().get('OK-DUMMY')"></s:text>
                </p>
                <img src="${pageContext.request.contextPath}/img/liv-close-moradoM.png"
                    onclick="cerrar('mi_msj_war');">
            </div>
        </s:if>


		<s:form id="form_capac" action="capacgeomkp-guardaCapacidades" namespace="/Config"
			onsubmit="showLoader();" method="post">
			<div class="area2">
				<div class="botonGris02">Configuraci&oacute;n de Capacidades MKP Geolocalizados</div>
				<div class="obliga">
					<span>* Datos obligatorios</span>
				</div>
				


				<div class="fondoForm">
					<input type="hidden" name="hd3pl" id="hd3pl"/>
					<input type="hidden" name="hdhubid" id="hdhubid"/>
                    <input type="hidden" name="_3PLPriority" id="_3PLPriority"/>
					<input type="hidden" name="hdhubidanterior" id="hdhubidanterior"/>
                    <s:if test="centroSeleccionado != null">
                        <div class="capGeoFEEContainer">
                            <div class="capGeoFEETable">
                                <div class="capGeoFEEHeader">Capacidad en FEE</div>
                                <div class="capGeoFEEBody">
                                    <div class="capGeoFEERow">
                                        <div>HOY</div>
                                        <div>MA&Ntilde;ANA</div>
                                    </div>
                                    <div class="capGeoFEERow">
                                        <s:if test="centroSeleccionado.hd0d">
                                            <div class="capGeoAbierta">Abierta</div>
                                        </s:if>
                                        <s:else>
                                            <div class="capGeoCerrada">Cerrada</div>
                                        </s:else>
                                        <s:if test="centroSeleccionado.hd1d">
                                            <div class="capGeoAbierta">Abierta</div>
                                        </s:if>
                                        <s:else>
                                            <div class="capGeoCerrada">Cerrada</div>
                                        </s:else>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </s:if>
                    <s:else>
                        <br>
                        <br>
                    </s:else>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Centro:</li>
						<li class="rformaTexto">							
							<input type="text" id="_milista" class="campo" name="strIdCompuesto" 
								value="${strIdCompuesto}" list="_centros" placeholder="-- SELECCIONA --" onchange="getCentros()">
							<datalist id="_centros">
								<s:iterator id="lcen" value="#attr.SESION_LIST_CENTER" status="i">
									<option value="<s:text name="#lcen.centroEmpresa"/>,<s:text name="#lcen.centroNombre"/>" >
								</s:iterator>
							</datalist>						
						</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_centroId') != null">
								<s:property value="getFieldErrors().get('err_centroId')[0]" />
							</s:if></li>
					</ul>					
					<s:if test="%{#session.SESION_LIST_PROV != null && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('CREATE'))}">
						<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Proveedor:<br><p style="margin:0px;font-size:13px; color:blue">(Campo para agregar nuevo)</p></li>
							<li class="rformaTexto">
								<s:select name="_3plId" id="_listProv" cssClass="campo" list="#attr.SESION_LIST_PROV" 
											listKey="_3PLID" listValue="_3PLNombre" headerKey="" headerValue="-- SELECCIONAR --"/>							
							</li>
						</ul>
						<!-- <ul class="renglonForma">
							<li class="lt14ngro">Hub:<br></li>
							<li class="rformaTexto">
								<s:select name="strhubId" id="selectHub" cssClass="campo" list="lista_hubs" listKey="hubID"
									listValue="hubNombre" headerValue="-- CAP. DEL CENTRO --" headerKey=""/>
							</li>
						</ul> -->
					</s:if>					
					<br>
					<br>
					<div id="secTabla" class="capaTablaResp">
						<table role="table" id="genericTable" class="tablaResp">
							<thead role="rowgroup">
								<tr role="row" class="leyendaPagsD">
                                    <th role="columnheader">Prioridad</th>
									<th role="columnheader">3PL</th>
									<th role="columnheader">CenProx</th>
									<th role="columnheader">Capacidad Est&aacute;ndar</th>
									<th role="columnheader">Capacidad Semanal</th>
									<s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('DELETE')}">
									<th role="columnheader">Eliminar</th>
									</s:if>
								</tr>
							</thead>
							<tbody role="rowgroup">
								<s:if test="%{#session.SESION_LIST_CAPAC != null && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('READ')
								 || #session.SESION_PRIV_MODULO.contains('DELETE') || #session.SESION_PRIV_MODULO.contains('UPDATE')|| #session.SESION_PRIV_MODULO.contains('PRIORIDADES'))}">
									<s:set var="idCompuesto" value="strIdCompuesto"/>
									<s:iterator id="capacidad" value="%{#session.SESION_LIST_CAPAC}">
										<tr role="row" class="renglonRegistro" id="${capacidad._3PLID}">
                                            <td role="cell" class="renglonCelda" id="${capacidad._3PLID}-priority">
                                                <s:if test="#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE') || #session.SESION_PRIV_MODULO.contains('CREATE')|| #session.SESION_PRIV_MODULO.contains('PRIORIDADES')">
                                                	<s:select id="lstPriority" name="#capacidad._3PLPrioridad"  
                                                          cssClass="campo-width-auto" list="#attr.SESION_LIST_PRIORIDADES" 
                                                          listKey="value" listValue="value" />
                                                	<a id="actionPriority" class="lt13rosa"onclick="actualizarPrioridad('${capacidad._3PLID}');">
	                                                    <img src="${pageContext.request.contextPath}/img/actualizar.png" width="20" height="20" >
	                                                </a>
                                                </s:if>
                                                <s:else>
                                                	<s:select id="lstPriority" name="#capacidad._3PLPrioridad"  
                                                          cssClass="campo-width-auto" list="#attr.SESION_LIST_PRIORIDADES" 
                                                          listKey="value" listValue="value" 
                                                          disabled="true" />
                                                </s:else>
                                            </td>								
											<td role="cell" class="renglonCelda"><s:text name="#capacidad._3PLNombre" /></td>

											<td role="cell" class="renglonCelda">
												<s:if test="#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('UPDATE') || #session.SESION_PRIV_MODULO.contains('CREATE')">
													<s:select name="#capacidad.hub" id="selectHub" cssClass="campo" list="#capacidad.listaHub"
													listKey="hubID" listValue="hubNombre" headerKey="" onchange=""
													headerValue="-" disabled="true"/>
													<!-- <a id="updateHub" class="lt13rosa"onclick="showLoader();operacion('A','${capacidad._3PLID}','${capacidad.hub}')">
														<img src="${pageContext.request.contextPath}/img/actualizar.png" width="20" height="20">
													</a> -->
												</s:if>
												<s:else>
													<s:select name="#capacidad.hub" id="selectHub" cssClass="campo" list="#capacidad.listaHub"
													listKey="hubID" listValue="hubNombre" headerKey=""  onchange=""
													headerValue="-" disabled="true"/>
												</s:else>
											</td>
											<td role="cell" class="renglonCelda">
												<center>
													<s:a action="capacgeomkp-showDetailStd" cssClass="lt13rosa" namespace="/Config" onclick="showLoader();loadIdCom()">
														<img src="${pageContext.request.contextPath}/img/calendar.jpg" width="30" height="20">
														<s:param name="_3plBean._3PLID" value="#capacidad._3PLID" />
														<s:param name="_3plBean._3PLAlias" value="#capacidad._3PLAlias" />
														<s:param name="_3plBean._3PLNombre" value="#capacidad._3PLNombre" />
														<s:param name="strIdCompuesto" value="#idCompuesto" />
														<s:param name="hubCentro3PLBean.hubId" value="#capacidad.hub"/>
													</s:a>
												</center>
												
											</td>
											<td role="cell" class="renglonCelda">
												<center>
													<s:a action="capacgeomkp-showDetailOvr" cssClass="lt13rosa" namespace="/Config" onclick="showLoader();loadIdCom()">
														<img src="${pageContext.request.contextPath}/img/calendar.jpg" width="30" height="20">
														<s:param name="_3plBean._3PLID" value="#capacidad._3PLID" />
														<s:param name="_3plBean._3PLAlias" value="#capacidad._3PLAlias" />
														<s:param name="_3plBean._3PLNombre" value="#capacidad._3PLNombre" />
														<s:param name="strIdCompuesto" value="#idCompuesto" />
														<s:param name="hubCentro3PLBean.hubId" value="#capacidad.hub"/>
													</s:a>
												</center>
											</td>
											<s:if test="%{#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('DELETE')}">
											<td role="cell" class="renglonCelda">
												<center>
													
													<s:a action="capacgeomkp-deleteCapacStd" cssClass="lt13rosa" namespace="/Config" onclick="showLoader();loadIdCom()">
														<img src="${pageContext.request.contextPath}/img/delete.jpg" width="20" height="20">
														<s:param name="_3plBean._3PLID" value="#capacidad._3PLID" />
														<s:param name="_3plBean._3PLAlias" value="#capacidad._3PLAlias" />
														<s:param name="_3plBean._3PLNombre" value="#capacidad._3PLNombre" />
														<s:param name="strIdCompuesto" value="#idCompuesto" />
														<s:param name="hubCentro3PLBean.hubId" value="#capacidad.hub"/>
													</s:a>
												</center>
											</td>
											</s:if>											
										</tr>
									</s:iterator>
								</s:if>
							</tbody>
						</table>
					</div>
					<br> <br>

				</div>
				<br>
			</div>

			<br>
			<s:if test="%{#session.SESION_LIST_PROV != null && (#session.SESION_PRIV_MODULO.contains('ALL') || #session.SESION_PRIV_MODULO.contains('CREATE'))}">
				<div class="secBotones">
					<button class="botonRosaM" id="benviar" >Agregar Proveedor</button>
				</div>
			</s:if>
			<s:if test="isAdmin() || hasPrivilege(\"Otros\",\"EVENT-CAPA-G\")">
				<div style="width: 3em;"></div>
				<div class="secBotones">
                    <s:a action="capacgeomkp-showCapacidadesGeoEventos.action" namespace="/Config" onclick="showLoader();loadIdCom()">
                        <div class="botonRosaM" >Eventos</div>
                        <s:param name="strIdCompuesto" value="#idCompuesto" />
                    </s:a>
                </div>
			</s:if>
		</s:form>
	</div>


</body>
</html>