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
<script type="text/javascript">
	$(window).load(function() {
	    $(".loader").fadeOut("slow");
	});
	document.addEventListener("contextmenu", function(e){
	    e.preventDefault();
	}, false);


	function consultar(){
		$(".loader").fadeIn();
		document.getElementById('pfmform').action = "${pageContext.request.contextPath}/Paqueteria/pfm-buscaPerformance.action";
		document.getElementById('pfmform').submit();
	}
	function obtenerCentros3PL(){
		$(".loader").fadeIn();
		document.getElementById('pfmform').action = "${pageContext.request.contextPath}/Paqueteria/pfm-obtenerCentros3PL.action";
		document.getElementById('pfmform').submit();
	}
</script>
</head>
<body>
	<div class="loader"></div>
	<%@include file="/jsp/menu.jsp"%>
	
	<s:form name="pfmform" id="pfmform" action="pfm-buscaPerformance" namespace="/Paqueteria" method="post" onsubmit="showLoader();" >
		
		<div class="area">
			<!-- titulo desktop -->
			<div class="lt11grisD">
				<ul class="tituloDesktop">
					<li>Mensajer&iacute;a
					<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Performance de usuario</li>
				</ul>
			</div>
			
			<div class="botonGris02M" style="cursor: pointer;" onclick="ocultaMuestra('_formulario');">
				<svg style="width:15px" aria-hidden="true" focusable="false" data-prefix="fas" data-icon="angle-down" class="svg-inline--fa fa-angle-down fa-w-10" role="img" viewBox="0 0 320 512"><path fill="#FFFFFF" d="M143 352.3L7 216.3c-9.4-9.4-9.4-24.6 0-33.9l22.6-22.6c9.4-9.4 24.6-9.4 33.9 0l96.4 96.4 96.4-96.4c9.4-9.4 24.6-9.4 33.9 0l22.6 22.6c9.4 9.4 9.4 24.6 0 33.9l-136 136c-9.2 9.4-24.4 9.4-33.8 0z"></path></svg>
				&nbsp; Performance de usuario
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
					&nbsp; Performance de usuario
					
				</div>
				
				<div class="obliga">
					<span>* Datos obligatorios</span>
				</div>
				
				<div id="_formulario" style="display: none;">
				<div class="fondoForm">
					<br />
					
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Repartidor:</li>
						<li class="lt14ngro">
							<input type="text" name="repartidor" id="_repartidor" class="campo" maxlength="40"
								oninput="myMaxLength(this,40);" value="${repartidor}" />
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
							<input type="text" name="fecini" id="_fecini" class="campo" placeholder="YYYYMMDD"
							maxlength="8" onkeypress="return onlyNumbers(event);"
							onkeyup="numberMobile(event);" oninput="myMaxLength(this,8);"
							value="${fecini}" />
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_fecini') != null">
								<s:property value="getFieldErrors().get('err_fecini')[0]" />
								<script>
									document.getElementById('_fecini').focus();
								</script>
							</s:if></li>
					</ul>
					
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Fecha fin:</li>
						<li class="rformaTexto">
							<input type="text" name="fecfin" id="_fecfin" class="campo" placeholder="YYYYMMDD"
							maxlength="8" onkeypress="return onlyNumbers(event);"
							onkeyup="numberMobile(event);" oninput="myMaxLength(this,8);"
							value="${fecfin}" />
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_fecfin') != null">
								<s:property value="getFieldErrors().get('err_fecfin')[0]" />
								<script>
									document.getElementById('_fecfin').focus();
								</script>
							</s:if></li>
					</ul>
					<br />
				</div>
				<br/>
				<div class="secBotones">
					<button class="botonRosaM" id="benviar" onclick="consultar();">Consultar</button>
				</div>
				</div>
				
				<br><br><br>
				
				<s:if test="pf != null">
				<div class="fondoForm">
					<br />
					<style>
						@media screen and (max-device-width: 767px) {
							table#ususTable td:nth-of-type(1):before { content: "Repartidor"; }
							table#ususTable td:nth-of-type(2):before { content: "Tot ent rec"; }
							table#ususTable td:nth-of-type(3):before { content: "Ent exitosas"; }
							table#ususTable td:nth-of-type(4):before { content: "Ent no existosas"; }
							table#ususTable td:nth-of-type(5):before { content: "Imp existosas"; }
							table#ususTable td:nth-of-type(6):before { content: "Imp no existosas"; }
							table#ususTable td:nth-of-type(7):before { content: "Des nacional"; }
							table#ususTable td:nth-of-type(8):before { content: "Des zona"; }
							table#ususTable td:nth-of-type(9):before { content: "Tu desempe\uf1o"; }
						}
					</style>
					<div id="secTabla" class="capaTablaResp">
			    		<table id="ususTable" role="table" class="tablaResp">
							<thead role="rowgroup">
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">Repartidor</th>
									<th role="columnheader">Total entregas recolectadas</th>
									<th role="columnheader">Entregas exitosas</th>
									<th role="columnheader">Entregas no existosas</th>
									<th role="columnheader">Importe existosas</th>
									<th role="columnheader">Importe no existosas</th>
									<th role="columnheader">Desempe&ntilde;o nacional</th>
									<th role="columnheader">Desempe&ntilde;o zona</th>
									<th role="columnheader">Tu desempe&ntilde;o</th>
								</tr>
							</thead>
							<tbody role="rowgroup">
								<tr role="row" class="renglonRegistro">
									<td role="cell" class="renglonCelda"><s:text name="pf.id_usuario"/></td>
									<td role="cell" class="renglonCelda"><s:text name="pf.tot_entregas"/></td>
									<td role="cell" class="renglonCelda"><s:text name="pf.entregas_exitosas"/></td>
									<td role="cell" class="renglonCelda"><s:text name="pf.noentregadas"/></td>
									<td role="cell" class="renglonCelda">
										<s:if test="pf.importe_entregadas != null">
											$<s:text name="pf.importe_entregadas"/>
										</s:if>&nbsp;
									</td>
									<td role="cell" class="renglonCelda">
										<s:if test="pf.importe_noentregadas != null">
											$<s:text name="pf.importe_noentregadas"/>
										</s:if>&nbsp;
									</td>
									<td role="cell" class="renglonCelda"><s:text name="pf.desempeno_nacional"/>%</td>
									<td role="cell" class="renglonCelda"><s:text name="pf.desempeno_zona"/>%</td>
									<td role="cell" class="renglonCelda"><s:text name="pf.desempeno"/>%</td>
								</tr>
							</tbody>
						</table>
					</div>
					<br />
				</div>
				</s:if>
				
				<br>
			</div>
		</div>
	</s:form>

</body>
</html>