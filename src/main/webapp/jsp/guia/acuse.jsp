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

<script type="text/javascript" src="${pageContext.request.contextPath}/js/util.js"></script>
<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>
<script type="text/javascript" src="${pageContext.request.contextPath}/js/BrowserPrint-2.0.0.75.min.js"></script>
<script type="text/javascript" src="${pageContext.request.contextPath}/js/printZPL.js"></script>
<script type="text/javascript" src="${pageContext.request.contextPath}/js/guias.js"></script>

</head>
<body>
	<%@include file="/jsp/menu.jsp"%>

	<s:form name="guia" id="guia" action="guia-imprimirGuias" namespace="/Guia" method="post" >
		<div class="area">

			<!-- titulo desktop -->
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>Gu&iacute;as
					<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Impresi&oacute;n</li>
				</ul>
			</div>

			<div class="botonGris02M">Generaci&oacute;n de acuses de recibo</div>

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
				<div class="botonGris02">Generaci&oacute;n de acuses de recibo</div>
				<div class="obliga">
					<span>* Datos obligatorios</span>
				</div>
				
				<!-- ** Seccion fin acuse admin ** -->
				<s:if test="isAdmin() || hasPrivilege(\"Otros\",\"ACUSE-FIN-ESC\")">
					<div class="fondoForm">
						<br />
						<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Centro:</li>
							<li class="rformaTexto">
								<input type="text" id="_txtcentros" class="campo" name="idcompuesto" autocomplete="off"
									value="${idcompuesto}" list="_centros" placeholder="-- SELECCIONA --" onblur="buscaUsuariosCombo();">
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
							<li class="lt14ngro"><span class="lt13rojo">*</span>Usuario:</li>
							<li class="rformaTexto">
								<input type="text" id="_txtusuarios" class="campo" name="usuario" 
									value="${usuario}" list="_usuarios" placeholder="-- SELECCIONA --">
								<datalist id="_usuarios">
									<s:iterator id="lusus" value="#session.SESION_USUARIOS_LIST" status="i">
										<option value="<s:text name="#lusus.usuarioId"/>">
									</s:iterator>
								</datalist>
							</li>
							<li class="lt13rojo">
								<s:if test="getFieldErrors().get('err_usuario') != null">
									<s:property value="getFieldErrors().get('err_usuario')[0]"/>
								</s:if>
							</li>
						</ul>
						<br/>
					</div>
					<br/>
					<div class="secBotones">
						<button type="button" class="botonGris03DescargaM" id="btn_finAcuseAdmin" onclick="finAcuseAdministrador(event,'${pageContext.request.contextPath}');">Fin de escaneo</button>
						<br/><br/><br/>
					</div>
				</s:if>
				
				<!-- ** Seccion impresion ** -->
				<div class="fondoForm">
					<br/>
					<ul class="renglonForma">
					
						<li class="lt14ngro"><span class="lt13rojo">*</span>&nbsp;</li>
						<li class="rformaTexto">
							<input type="text" id="_variable" name="variable" class="campo" maxlength="30"
								onkeyup="this.value = this.value.toUpperCase();"/>
							<script type="text/javascript">
								document.getElementById("_variable").focus();
								var miinput = document.getElementById("_variable");
								miinput.addEventListener("keyup", function(event) {
									if (event.keyCode === 13) {
										event.preventDefault();
									    document.getElementById("bimprimir").click();
									}
								});
							</script>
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
					<ul class="renglonForma">
						<li class="lt14ngro">&nbsp;</li>
						<li class="rformaTexto"><nobr>
								<input type="radio" name="tipoBusqueda" class="campoRadio" value="lp" checked/>
								LP
							</nobr></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro">&nbsp;</li>
						<li class="rformaTexto"><nobr>
								<input type="radio" name="tipoBusqueda" class="campoRadio" value="guia" />
								Gu&iacute;a
							</nobr></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro">&nbsp;</li>
						<li class="rformaTexto"><nobr>
								<input type="radio" name="tipoBusqueda" class="campoRadio" value="referencia" /> 
								Referencia
							</nobr></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro">&nbsp;</li>
						<li class="rformaTexto"><nobr>
								<input type="radio" name="tipoBusqueda" class="campoRadio" value="remision" /> 
								Remisi&oacute;n
							</nobr></li>
					</ul>
					<br/>
				</div>
				<br/>
				<div class="secBotones">
				<!--  	<s:if test="privAll==true || privRead==true || privCreate==true">
						<button type="button" class="botonRosaM" id="bimprimir" onclick="imprimir('${pageContext.request.contextPath}');">Imprimir</button>
					</s:if> -->
					<s:if test="privAll==true || privCreate==true">
						<s:if test="acuseIniciado==true">
							<button type="button" class="botonGris03DescargaM" id="btn_finAcuse" onclick="finAcuse('${pageContext.request.contextPath}');">Fin de escaneo</button>
						</s:if>
						<s:else>
							<button type="button" class="botonRosaM" id="btn_inicioAcuse" onclick="inicioAcuse('${pageContext.request.contextPath}');">Inicio de escaneo</button>
						</s:else>
					</s:if>
					<br/><br/><br/>
				</div>
				
				<!-- ** Seccion busquedas ** -->
				<div class="fondoForm">
					<br/>
					<ul class="renglonForma">
						<li class="lt14ngro">Fecha:</li>
						<li class="rformaTexto">
							<input type="text" name="fecini" id="_fecini" class="campo" placeholder="YYYYMMDD"
								maxlength="8" onkeypress="return onlyNumbers(event);"
								onkeyup="numberMobile(event);" oninput="myMaxLength(this,8);"
								value="${fecini}" />
						</li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro">No. Folio:</li>
						<li class="rformaTexto">
							<input type="text" id="_folioID" name="folioID" class="campo" value="${folioID}"
								onkeypress="return onlyNumbers(event);" onkeyup="numberMobile(event);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_folioID') != null">
								<s:property value="getFieldErrors().get('err_folioID')[0]" />
								<script>
									document.getElementById('_folioID').focus();
								</script>
							</s:if>
						</li>
					</ul>
					<br/>
				</div>
				<br/>
				<div class="secBotones">	
					<s:if test="privAll==true || privRead==true">
						<button type="button" class="botonRosaM" id="bbuscar" onclick="buscarFolios('${pageContext.request.contextPath}');">Buscar</button>
					</s:if>
					<br/><br/><br/>
				</div>
				
				<!-- ** Seccion listas ** -->
				<div class="fondoForm">
					<br>
					<div id="noImp" style="width:100%; height:200px; overflow:auto;">
						<style>
							@media screen and (max-device-width: 767px) {
								table#tableFoliosImp td:nth-of-type(1):before { content: "Folio"; }
								table#tableFoliosImp td:nth-of-type(2):before { content: "Proveedor"; }
								table#tableFoliosImp td:nth-of-type(3):before { content: "Total"; }
								table#tableFoliosImp td:nth-of-type(4):before { content: ""; }
							}
						</style>
						<table role="table" class="tablaResp" id="tableFoliosImp">
							<thead role="rowgroup">
								<tr role="row" class="leyendaPagsD">
									<th colspan="4">Folios generados listos para imprimir</th>
								</tr>
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">Folio</th>
									<th role="columnheader">Proveedor</th>
									<th role="columnheader">Total</th>
									<th role="columnheader"></th>
								</tr>
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader"><input type="text" id="_folio1" class="campoFiltro" onkeyup="filtroEspecifico(0, this.id, 'tableFoliosImp');"/></th>
									<th role="columnheader"><input type="text" id="_proveedor2" class="campoFiltro" onkeyup="filtroEspecifico(1, this.id, 'tableFoliosImp');"/></th>
									<th role="columnheader"></th>
								    <th role="columnheader"></th>
								</tr>
							</thead>
							<tbody role="rowgroup">
								<s:iterator id="folioRow" value="#attr.SESION_LISTA_FOLIOS_IMP" status="i">
								<tr role="row" class="renglonRegistro">
									<td role="cell" class="renglonCelda">
										<s:text name="#folioRow.folioID"/>
									</td>
									<td role="cell" class="renglonCelda">
										<s:text name="#folioRow.plNombre"/>
									</td>
									<td role="cell" class="renglonCelda">
										<s:text name="#folioRow.noGuias"/>
									</td>
									<td role="cell" class="renglonCelda">
										<button type="button" class="botonRosaM" id="biacuse" onclick="imprimirAcuse(<s:text name="#folioRow.folioID"/>,'${pageContext.request.contextPath}');">Imprimir acuse</button>
									</td>
								</tr>
								</s:iterator>
							</tbody>
						</table>
					</div>
				</div>
				<br>
				<div class="fondoForm">
					<br>
					<div id="noImp" style="width:100%; height:200px; overflow:auto;">
						<style>
							@media screen and (max-device-width: 767px) {
								table#tableFoliosNoF td:nth-of-type(1):before { content: "Folio"; }
								table#tableFoliosNof td:nth-of-type(2):before { content: "Proveedor"; }
								table#tableFoliosNof td:nth-of-type(3):before { content: "Total"; }
							}
						</style>
						<table role="table" class="tablaResp" id="tableFoliosNoF">
							<thead role="rowgroup">
								<tr role="row" class="leyendaPagsD">
									<th colspan="3">Folios generados no finalizados</th>
								</tr>
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">Folio</th>
									<th role="columnheader">Proveedor</th>
									<th role="columnheader">Total</th>
								</tr>
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader"><input type="text" id="_folio2" class="campoFiltro" onkeyup="filtroEspecifico(0, this.id, 'tableFoliosNoF');"/></th>
									<th role="columnheader"><input type="text" id="_proveedor2" class="campoFiltro" onkeyup="filtroEspecifico(1, this.id, 'tableFoliosNoF');"/></th>
									<th role="columnheader"></th>
								</tr>
							</thead>
							<tbody role="rowgroup">
								<s:iterator id="folioRow" value="#attr.SESION_LISTA_FOLIOS_NOF" status="i">
								<tr role="row" class="renglonRegistro">
									<td role="cell" class="renglonCelda">
										<s:text name="#folioRow.folioID"/>
									</td>
									<td role="cell" class="renglonCelda">
										<s:text name="#folioRow.plNombre"/>
									</td>
									<td role="cell" class="renglonCelda">
										<s:text name="#folioRow.noGuias"/>
									</td>
								</tr>
								</s:iterator>
							</tbody>
						</table>
					</div>
				</div>
				<br/>
			</div>

			<br />
			
			<s:if test="#attr.SESION_GUIAPRINT!=null && !#attr.SESION_GUIAPRINT.etiqueta.equals(\"\")">
				<input type="hidden" value="${attr.SESION_GUIAPRINT.etiqueta}" id="hdnEtiqueta"/>
				<iframe id="frmImpresion" style="display:none;"></iframe>
				<s:if test="boce==true">
					<select id="selected_device" onchange=onDeviceSelected(this); style="display:none;"></select>
					<script>
						//imprimeComplejo();
							applicationType = "text/plain"   						
						    var etiqueta = document.getElementById('hdnEtiqueta').value;
							transformaB64toPDF2(etiqueta, 'frmImpresion',applicationType );						
					</script>
				</s:if>
				<s:else>
					<script>
						var applicationType = "application/pdf";
					</script>
					<s:if test="ups==true">
						<script>
							applicationType = "image/gif";
						</script>
					</s:if>
					<script>
						var etiqueta = document.getElementById('hdnEtiqueta').value;
						transformaB64toPDF(etiqueta, 'frmImpresion', applicationType); 
					</script>
				</s:else>
			</s:if>
		</div>
	</s:form>
	
</body>
</html>