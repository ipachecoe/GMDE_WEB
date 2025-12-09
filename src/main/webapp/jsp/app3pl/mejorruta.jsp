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
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/basicos.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/movil.css" media="(max-device-width:767px)">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/desktop.css" media="(min-device-width:768px)">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/fonts.css">

<meta name="viewport" content="width=device-width, initial-scale=1.0,user-scalable=no">

<script type="text/javascript" src="${pageContext.request.contextPath}/js/util.js"></script>
<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>
<script src="https://maps.googleapis.com/maps/api/js?libraries=geometry&key=<%=session.getAttribute("SESION_KEY_GOOGLE")%>"></script>
<script type="text/javascript">
	$(window).load(function() {
	    $(".loader").fadeOut("slow");
	});
	document.addEventListener("contextmenu", function(e){
	    e.preventDefault();
	}, false);

	function consultar(){
		$(".loader").fadeIn();
		document.getElementById('mrform').action = "${pageContext.request.contextPath}/Paqueteria/mr-consultarMejorRuta.action";
		document.getElementById('mrform').submit();
	}
	function seleccionar(usuarioid){
		$(".loader").fadeIn();
		document.getElementById('mrform').action = "${pageContext.request.contextPath}/Paqueteria/mr-seleccionarUsuario.action?usuarioid=" + usuarioid;
		document.getElementById('mrform').submit();
	}
	function historiaRuta(usuarioid){
		$(".loader").fadeIn();
		document.getElementById('mrform').action = "${pageContext.request.contextPath}/Paqueteria/mr-historiaRuta.action?usuarioid=" + usuarioid;
		document.getElementById('mrform').submit();
	}
	function obtenerCentros3PL(){
		$(".loader").fadeIn();
		document.getElementById('mrform').action = "${pageContext.request.contextPath}/Paqueteria/mr-obtenerCentros3PL.action";
		document.getElementById('mrform').submit();
	}
	function modificaPrioridad(usuarioid){
		$(".loader").fadeIn();
		var guias = "";
		$('input').each(function(index, value) {
			if(this.id.includes("guia")){
				guias = guias + $('#'+this.id).val() + ",";
			}
		});
		document.getElementById('aGuias').value = guias;
		
		document.getElementById('mrform').action = "${pageContext.request.contextPath}/Paqueteria/mr-modificaPrioridad.action?usuarioid=" + usuarioid;
		document.getElementById('mrform').submit();
	}
</script>
</head>
<body>
	<div class="loader"></div>
	<%@include file="/jsp/menu.jsp"%>
	
	<s:form name="mrform" id="mrform" action="mr-consultarMejorRuta" namespace="/Paqueteria" method="post" onsubmit="showLoader();" >
		
		<div class="area">
			<!-- titulo desktop -->
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>Mensajer&iacute;a
					<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Mejor Ruta</li>
				</ul>
			</div>
			
			<div class="botonGris02M" style="cursor: pointer;" onclick="ocultaMuestra('_formulario');">
				<svg style="width:15px" aria-hidden="true" focusable="false" data-prefix="fas" data-icon="angle-down" class="svg-inline--fa fa-angle-down fa-w-10" role="img" viewBox="0 0 320 512"><path fill="#FFFFFF" d="M143 352.3L7 216.3c-9.4-9.4-9.4-24.6 0-33.9l22.6-22.6c9.4-9.4 24.6-9.4 33.9 0l96.4 96.4 96.4-96.4c9.4-9.4 24.6-9.4 33.9 0l22.6 22.6c9.4 9.4 9.4 24.6 0 33.9l-136 136c-9.2 9.4-24.4 9.4-33.8 0z"></path></svg>
				&nbsp; Mejor Ruta 
			</div>
			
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
				<div class="botonGris02" style="cursor: pointer;" onclick="ocultaMuestra('_formulario');">
					<svg style="width:15px" aria-hidden="true" focusable="false" data-prefix="fas" data-icon="angle-down" class="svg-inline--fa fa-angle-down fa-w-10" role="img" viewBox="0 0 320 512"><path fill="#FFFFFF" d="M143 352.3L7 216.3c-9.4-9.4-9.4-24.6 0-33.9l22.6-22.6c9.4-9.4 24.6-9.4 33.9 0l96.4 96.4 96.4-96.4c9.4-9.4 24.6-9.4 33.9 0l22.6 22.6c9.4 9.4 9.4 24.6 0 33.9l-136 136c-9.2 9.4-24.4 9.4-33.8 0z"></path></svg>
					&nbsp; Mejor Ruta
					
				</div>
				
				<div class="obliga">
					<span>* Datos obligatorios</span>
				</div>
				
				<div id="_formulario" style="display: none;">
				<div class="fondoForm">
					<br />
					<s:if test="isAdmin()">
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Empresa:</li>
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
						<li class="lt14ngro"><span class="lt13rojo">&nbsp;</span>Centro:</li>
						<li class="rformaTexto">
							<input type="text" id="idcompuesto" name="idcompuesto" value="${idcompuesto}" autocomplete="off"
								class="campo" list="_centros" placeholder="-- SELECCIONA --">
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
							<li class="lt14ngro">3PL:</li>
						<li class="rformaTexto">
							<s:select name="pl3id" id="_pl3id" cssClass="campo" headerKey="" headerValue="-- SELECCIONA --"
							listKey="_3PLID" listValue="_3PLNombre" list="#session.SESION_3PL"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_pl3id') != null">
								<s:property value="getFieldErrors().get('err_pl3id')[0]"/>
								<script>document.getElementById('_pl3id').focus();</script>
							</s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">&nbsp;</span>Zona:</li>
						<li class="rformaTexto">
							<s:select name="zona" id="zonaID" cssClass="campo" headerValue="-- SELECCIONA --"
								list="#session.SESION_ZONAS" listKey="zonaID" listValue="nombre"
								headerKey="" onchange="obtenerCentros3PL();"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_zona') != null">
								<s:property value="getFieldErrors().get('err_zona')[0]" />
								<script>
									document.getElementById('zonaID').focus();
								</script>
							</s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">&nbsp;</span>Repartidor:</li>
						<li class="lt14ngro">
							<input type="text" name="repartidor" id="_repartidor" class="campo" maxlength="40"
								oninput="myMaxLength(this,40);" value="${repartidor}" /> &nbsp;
							ID Usuario: <input type="radio" name="tipoBusqueda" class="campoRadio" value="id" checked/>&nbsp;
							Nombre: <input type="radio" name="tipoBusqueda" class="campoRadio" value="nom" />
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
						<li class="lt14ngro"><span class="lt13rojo">*</span>Fecha inicio:</li>
						<li class="rformaTexto">
							<input type="date" name="fechaCal" id="_fecini" class="campo" value="${fechaCal}"/>
							<input type="hidden" name="fecini" value="${fecini}"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_fecini') != null">
								<s:property value="getFieldErrors().get('err_fecini')[0]" />
								<script>
									document.getElementById('_fecini').focus();
								</script>
							</s:if></li>
					</ul>
					<br />
				</div>
				<br/>
				<div class="secBotones">
					<input type="button" class="botonRosaM" id="benviar" value="Consultar" onclick="consultar();"/>
				</div>
				</div>
				
				<br><br><br>
				
				<s:if test="#attr.SESION_USUARIOS_CAB != null">
				<div class="fondoForm">
					<br />
					<style>
						@media screen and (max-device-width: 767px) {
							table#ususTable td:nth-of-type(1):before { content: "Repartidor"; }
							table#ususTable td:nth-of-type(2):before { content: "No. Guias"; }
							table#ususTable td:nth-of-type(3):before { content: "Exitosas"; }
							table#ususTable td:nth-of-type(4):before { content: "Vehiculo"; }
							table#ususTable td:nth-of-type(5):before { content: "Seleccionar"; }
						}
					</style>
					<div id="secTabla" class="capaTablaResp">
			    		<table id="ususTable" role="table" class="tablaResp">
							<thead role="rowgroup">
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">Repartidor</th>
									<th role="columnheader">No. Gu&iacute;as</th>
									<th role="columnheader">Exitosas</th>
									<th role="columnheader">Veh&iacute;culo</th>
									<th role="columnheader">Seleccionar</th>
								</tr>
							</thead>
							<tbody role="rowgroup">
								<s:iterator id="row" value="#attr.SESION_USUARIOS_CAB" status="i">
									<tr role="row" class="renglonRegistro">
										<td role="cell" class="renglonCelda"><s:text name="#row.usuarioid"/></td>
										<td role="cell" class="renglonCelda"><s:text name="#row.noGuias"/></td>
										<td role="cell" class="renglonCelda"><s:text name="#row.noExitosas"/></td>
										<td role="cell" class="renglonCelda">
											<s:if test="#row.vehiculo.placas != null">
												<s:text name="#row.vehiculo.placas"/> - <s:text name="#row.vehiculo.descripcion"/>
											</s:if>
										</td>
										<td role="cell" class="renglonCelda">
											<input type="button" class="botonRosaM" onClick="seleccionar('${row.usuarioid}');"  value="Seleccionar"/>
										</td>
									</tr>
								</s:iterator>
							</tbody>
						</table>
					</div>
					<br />
				</div>
				</s:if>
				
				<s:if test="#attr.SESION_RUTA_USU != null">
					<script type="text/javascript">
					$(document).ready(function() {
						
						$(document).on("click", ".arriba,.abajo", function(){
						      
						    var row = $(this).parents("tr:first");
						    var id = $(this).attr('id');
						    if ($(this).is(".arriba")) {
						        row.insertBefore(row.prev());
						    } else {
						        row.insertAfter(row.next());
						    }
						    acomodaOrden(id);
						});
							
					});
					</script>
					<div class="fondoForm">
						<input type="hidden" name="aGuias" id="aGuias" />
						<br />
						<style>
							@media screen and (max-device-width: 767px) {
								table#detallTable td:nth-of-type(1):before { content: "Orden"; }
								table#detallTable td:nth-of-type(2):before { content: "Guia"; }
								table#detallTable td:nth-of-type(3):before { content: "Cliente"; }
								table#detallTable td:nth-of-type(4):before { content: "Direccion"; }
								table#detallTable td:nth-of-type(5):before { content: "Geoposicion"; }
								table#detallTable td:nth-of-type(6):before { content: "Tiempo est.(min)"; }
								table#detallTable td:nth-of-type(7):before { content: "Estatus"; }
								table#detallTable td:nth-of-type(8):before { content: "Nuevo orden"; }
								table#detallTable td:nth-of-type(9):before { content: "Prioridad"; }
							}
						</style>
						<div id="secTabla1" class="capaTablaResp">
				    		<table id="detallTable" role="table" class="tablaResp">
								<thead role="rowgroup">
									<tr role="row" class="leyendaPagsD">
										<th role="columnheader">Orden</th>
										<th role="columnheader">
											No. Gu&iacute;a
										</th>
										<th role="columnheader">Cliente</th>
										<th role="columnheader">Direcci&oacute;n</th>
										<th role="columnheader">Geoposici&oacute;n</th>
										<th role="columnheader">Tiempo est.(min)</th>
										<th role="columnheader">Estatus</th>
										<th role="columnheader">Nuevo orden</th>
										<th role="columnheader">Prioridad</th>
									</tr>
								</thead>
								<tbody role="rowgroup">
									<s:iterator id="rowU" value="#attr.SESION_RUTA_USU" status="i">
										<tr role="row" class="renglonRegistro">
											<td role="cell" class="renglonCelda">
												<s:text name="#rowU.orderID"/>
												&nbsp;
											</td>
											<td role="cell" class="renglonCelda">
												<s:if test="#rowU.guiaID != null">
													<s:text name="#rowU.guiaID"/>
												</s:if>
												<input type="hidden" id="guia${i.index}" value="${rowU.guiaID}"/>
												&nbsp;
											</td>
											<td role="cell" class="renglonCelda">
												<s:if test="#rowU.nombre_cliente != null">
													<s:text name="#rowU.nombre_cliente"/>
												</s:if>
												&nbsp;
											</td>
											<td role="cell" class="renglonCelda">
												<s:if test="#rowU.calle_cliente != null">
													<s:text name="#rowU.calle_cliente"/>&nbsp;
													<s:text name="#rowU.num_ext_cliente"/>&nbsp;
													<s:text name="#rowU.colonia_cliente"/>&nbsp;
													<s:text name="#rowU.delegacion_municipio_cliente"/>&nbsp;
													<s:text name="#rowU.estado_cliente"/>
												</s:if>
												&nbsp;
											</td>
											<td role="cell" class="renglonCelda">
												<s:if test="#rowU.lat_cliente != null">
													<s:text name="#rowU.lat_cliente"/>&nbsp;
													<s:text name="#rowU.lng_cliente"/>
												</s:if>
												&nbsp;
											</td>
											<td role="cell" class="renglonCelda">
												<s:if test="#rowU.tiempo_ruta != null">
													<s:text name="#rowU.tiempo_ruta"/>
												</s:if>
												&nbsp;
											</td>
											<td role="cell" class="renglonCelda">
												<s:if test="#rowU.estatus != null">
													<s:text name="#rowU.estatus"/>
												</s:if>
												&nbsp;
											</td>
											<td role="cell" class="renglonCelda">
												<input class="campoTab" type="text" id="orden${i.index}" value="${i.index+1}"/>
												&nbsp;
											</td>
											<td role="cell" class="renglonCelda">
												<s:if test="mostrarCambioRuta == true">
													<svg id="arr_${i.index}" style="width:15px" aria-hidden="true" focusable="false" data-prefix="fas" data-icon="angle-up" class="svg-inline--fa fa-angle-up fa-w-10 arriba" role="img" viewBox="0 0 320 512"><path fill="#000000" d="M177 159.7l136 136c9.4 9.4 9.4 24.6 0 33.9l-22.6 22.6c-9.4 9.4-24.6 9.4-33.9 0L160 255.9l-96.4 96.4c-9.4 9.4-24.6 9.4-33.9 0L7 329.7c-9.4-9.4-9.4-24.6 0-33.9l136-136c9.4-9.5 24.6-9.5 34-.1z"></path></svg>
													<svg id="aba_${i.index}" style="width:15px" aria-hidden="true" focusable="false" data-prefix="fas" data-icon="angle-down" class="svg-inline--fa fa-angle-down fa-w-10 abajo" role="img" viewBox="0 0 320 512"><path fill="#000000" d="M143 352.3L7 216.3c-9.4-9.4-9.4-24.6 0-33.9l22.6-22.6c9.4-9.4 24.6-9.4 33.9 0l96.4 96.4 96.4-96.4c9.4-9.4 24.6-9.4 33.9 0l22.6 22.6c9.4 9.4 9.4 24.6 0 33.9l-136 136c-9.2 9.4-24.4 9.4-33.8 0z"></path></svg>
												</s:if>
												&nbsp;
											</td>
										</tr>
									</s:iterator>
								</tbody>
								<tbody role="rowgroup">
									<s:iterator id="rowF" value="#attr.SESION_RUTA_USU_FIN" status="j">
										<tr role="row" class="renglonRegistro">
											<td role="cell" class="renglonCelda">
												<s:text name="#rowF.orderID"/>
												&nbsp;
											</td>
											<td role="cell" class="renglonCelda">
												<s:if test="#rowF.guiaID != null">
													<s:text name="#rowF.guiaID"/>
												</s:if>
												&nbsp;
											</td>
											<td role="cell" class="renglonCelda">
												<s:if test="#rowF.nombre_cliente != null">
													<s:text name="#rowF.nombre_cliente"/>
												</s:if>
												&nbsp;
											</td>
											<td role="cell" class="renglonCelda">
												<s:if test="#rowF.calle_cliente != null">
													<s:text name="#rowF.calle_cliente"/>&nbsp;
													<s:text name="#rowF.num_ext_cliente"/>&nbsp;
													<s:text name="#rowF.colonia_cliente"/>&nbsp;
													<s:text name="#rowF.delegacion_municipio_cliente"/>&nbsp;
													<s:text name="#rowF.estado_cliente"/>
												</s:if>
												&nbsp;
											</td>
											<td role="cell" class="renglonCelda">
												<s:if test="#rowF.lat_cliente != null">
													<s:text name="#rowF.lat_cliente"/>&nbsp;
													<s:text name="#rowF.lng_cliente"/>
												</s:if>
												&nbsp;
											</td>
											<td role="cell" class="renglonCelda">
												<s:if test="#rowF.tiempo_ruta != null">
													<s:text name="#rowF.tiempo_ruta"/>
												</s:if>
												&nbsp;
											</td>
											<td role="cell" class="renglonCelda">
												<s:if test="#rowF.estatus != null">
													<s:text name="#rowF.estatus"/>
												</s:if>
												&nbsp;
											</td>
											<td role="cell" class="renglonCelda">
												&nbsp;
											</td>
											<td role="cell" class="renglonCelda">
												&nbsp;
											</td>
										</tr>
									</s:iterator>
								</tbody>
							</table>
							<div class="secBotones">
								<s:if test="mostrarCambioRuta == true">
									<s:if test="mostrarPrior == true">
										<input type="button" class="botonRosaM" id="bmodpri" value="Cambiar prioridad" onclick="modificaPrioridad('${usuarioid}','${attr.SESION_RUTA_USU.size()}');"/>
									</s:if>
								</s:if>
							</div>
						</div>
						<br />
						
						<s:if test="#attr.SESION_RUTA_DETALLE != null">
						<style>
							@media screen and (max-device-width: 767px) {
								table#totalesTable td:nth-of-type(1):before { content: "Tipo"; }
								table#totalesTable td:nth-of-type(2):before { content: "Total"; }
							}
						</style>
						<div id="secTabla2" class="capaTablaResp">
				    		<table id="totalesTable" role="table" class="tablaResp">
								<thead role="rowgroup">
									<tr role="row" class="leyendaPagsD">
										<th role="columnheader">Tipo</th>
										<th role="columnheader">Total</th>
									</tr>
								</thead>
								<tbody role="rowgroup">
										<tr role="row" class="renglonRegistro">
										<td role="cell" class="renglonCelda">Total de entregas recolectadas</td>
										<td role="cell" class="renglonCelda">
											<s:if test="#attr.SESION_RUTA_DETALLE.entregadasRecolectadas != null">
												<s:text name="#attr.SESION_RUTA_DETALLE.entregadasRecolectadas"/>
											</s:if>
											&nbsp;
										</td>
									</tr>
									<tr role="row" class="renglonRegistro">
										<td role="cell" class="renglonCelda">Total sitios visitados</td>
										<td role="cell" class="renglonCelda">
											<s:if test="#attr.SESION_RUTA_DETALLE.sitiosVisitados != null">
												<s:text name="#attr.SESION_RUTA_DETALLE.sitiosVisitados"/>
											</s:if>
											&nbsp;
										</td>
									</tr>
									<tr role="row" class="renglonRegistro">
										<td role="cell" class="renglonCelda">Sitios en proceso</td>
										<td role="cell" class="renglonCelda">
											<s:if test="#attr.SESION_RUTA_DETALLE.enProceso != null">
												<s:text name="#attr.SESION_RUTA_DETALLE.enProceso"/>
											</s:if>
											&nbsp;
										</td>
									</tr>
									<tr role="row" class="renglonRegistro">
										<td role="cell" class="renglonCelda">Sitios por visitar</td>
										<td role="cell" class="renglonCelda">
											<s:if test="#attr.SESION_RUTA_DETALLE.sitiosPorVisitar != null">
												<s:text name="#attr.SESION_RUTA_DETALLE.sitiosPorVisitar"/>
											</s:if>
											&nbsp;
										</td>
									</tr>
									<tr role="row" class="renglonRegistro">
										<td role="cell" class="renglonCelda">Entregas exitosas</td>
										<td role="cell" class="renglonCelda">
											<s:if test="#attr.SESION_RUTA_DETALLE.entregadasExitosas != null">
												<s:text name="#attr.SESION_RUTA_DETALLE.entregadasExitosas"/>
											</s:if>
											&nbsp;
										</td>
									</tr>
									<tr role="row" class="renglonRegistro">
										<td role="cell" class="renglonCelda">Efictividad de la ruta</td>
										<td role="cell" class="renglonCelda">
											<s:if test="#attr.SESION_RUTA_DETALLE.efectividadRuta != null">
												<s:text name="#attr.SESION_RUTA_DETALLE.efectividadRuta"/>
											</s:if>
											&nbsp;
										</td>
									</tr>
								</tbody>
							</table>
							<div class="secBotones">
								<input type="button" class="botonRosaM" id="bhist" value="Historia ruta" onclick="historiaRuta('${usuarioid}');"/>
							</div>
						</div>
						</s:if>
						
						<s:if test="#attr.SESION_BITACORA_RUTAS != null">
						<BR/>
						<style>
							@media screen and (max-device-width: 767px) {
								table#bitacoraTable td:nth-of-type(1):before { content: "Detalle"; }
							}
						</style>
						<div id="secTabla3" class="capaTablaResp">
				    		<table id="bitacoraTable" role="table" class="tablaResp">
								<thead role="rowgroup">
									<tr role="row" class="leyendaPagsD">
										<th role="columnheader">Detalle</th>
									</tr>
								</thead>
								<tbody role="rowgroup">
								<s:iterator id="rowB" value="#attr.SESION_BITACORA_RUTAS" status="i">
									<tr role="row" class="renglonRegistro">
										<td role="cell" class="renglonCelda">
											<s:if test="#rowB.bitacoraDetalle != null">
												<s:text name="#rowB.bitacoraDetalle"/>
											</s:if>
											&nbsp;
										</td>
									</tr>
								</s:iterator>
								</tbody>
							</table>
						</div>
						</s:if>
						
						<br /><br /><br />
						<script type="text/javascript">
							var apiKey = '<%=session.getAttribute("SESION_KEY_GOOGLE")%>';
							var urlRoads = '<%=session.getAttribute("SESION_URL_ROADS")%>';
							var strRutasPoli = '${rutasPoli}';
							var strGeolocalizacion = '${geolocalizacion}';
							var strMarcadores = '${marcadores}';
						</script>
						<script type="text/javascript" src="${pageContext.request.contextPath}/jsp/app3pl/js/gMejorRuta.js"></script>
						<div style="text-align: center;margin-bottom: 20px; width:100%">
							<div id="map" class="divMapa"></div>
						</div>
						<!-- MAPAS -->
						<script>
							$(function () {
								initMap();
							});
					    </script>
						
					</div>
				</s:if>
				
				<br>
			</div>
		</div>
	</s:form>

</body>
</html>