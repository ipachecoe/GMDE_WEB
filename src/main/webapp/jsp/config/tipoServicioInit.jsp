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
			
	<script type="text/javascript">$(window).load(function() { $(".loader").fadeOut("slow"); });</script>
	<script type="text/javascript">
		function editTipoServicio(value) {
			if(!value) return;
			$(".loader").fadeIn();
			$('#editId').val(value);
			document.getElementById('form_tiposervicio').action = "${pageContext.request.contextPath}/Config/tiposervicio-tipoServicioAC.action";
			document.getElementById('form_tiposervicio').submit();
		}
		
		function nuevoTipoServicio() {
			$(".loader").fadeIn();
			document.getElementById('form_tiposervicio').action = "${pageContext.request.contextPath}/Config/tiposervicio-tipoServicioNew.action";
			document.getElementById('form_tiposervicio').submit();
		}
	</script>
	
	<style>
		@media screen and (max-device-width: 767px) {
			td:nth-of-type(1):before { content: "Tipo Servicio ID"; }
			td:nth-of-type(2):before { content: "Nombre"; }
			td:nth-of-type(3):before { content: "Estatus"; }	
			td:nth-of-type(4):before { content: "Acciones"; }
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
				<li>Configurar<li>
				<li>&nbsp;&gt;&nbsp;</li>
				<li class="tituloDesktopRosa">Tipo de Servicio</li>
			</ul>
		</div>
	
		<div class="botonGris02M">Configuraci&oacute;n Tipos de Servicio</div>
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
		<s:if test="getFieldErrors().get('warning') != null">
			<div class="cuadroAmarillo" id="mi_msj_war">
				<p>
					<s:text name="getFieldErrors().get('warning')"></s:text>
				</p>
				<img src="${pageContext.request.contextPath}/img/liv-close-amaM.png"
					onclick="cerrar('mi_msj_war');">
			</div>
		</s:if>
		
		
		<s:form id="form_tiposervicio" action="tiposervicio-initTipoServicio"  namespace="/Config"  method="post" onsubmit="showLoader();"> 	
			<div class="area2">
				<div class="botonGris02">Configuraci&oacute;n Tipos de Servicio</div>
				<br>
				<div class="fondoForm">
	    			<br><br>
								
					<!-- Tabla de Tipos de Servicio Disponibles -->
		    		<div id="secTabla" class="capaTablaResp">
						<table role="table" id="genericTable" class="tablaResp" style="max-height: 50px;">
							<thead role="rowgroup">
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">Tipo Servicio ID</th> 							
									<th role="columnheader">Nombre</th>
									<th role="columnheader">Estatus</th>
									<th role="columnheader">Acciones</th>
								</tr>
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">
										<input type="text" id="tipoServicioId_fitro" class="campoFiltro" 
											onkeyup="FunctionFiltro(0, this.id)"/>
									</th>
									<th role="columnheader">
										<input type="text" id="nombre_filtro" class="campoFiltro" 
											onkeyup="FunctionFiltro(1, this.id)"/>
									</th>
									<th role="columnheader">
										<input type="text" id="estatus_filtro" class="campoFiltro" 
											onkeyup="FunctionFiltro(2, this.id)"/>
									</th>
									<th role="columnheader"></th>								
								</tr>
							</thead>
							<tbody role="rowgroup">
								<s:iterator value="tipoServicioList"> 
								<tr role="row" class="renglonRegistro">									
									<td role="cell" class="renglonCelda" style="text-align:center"> 
										<s:property value="tipoServicioId"/>
									</td> 
									<td role="cell" class="renglonCelda" style="text-align:center">
										<s:property value="tipoServicioNombre"/>
									</td>	
									<s:if test="estatus.equals('Activo')">
										<td role="cell" class="renglonCelda" style="text-align:center; color: green;"> ${estatus} </td>
									</s:if>
									<s:else>
										<td role="cell" class="renglonCelda" style="text-align:center; color: red;"> ${estatus} </td>
									</s:else>
									
									<td role="cell" class="renglonCelda" style="text-align: center;">
										<button 
											class="botonGris03DescargaM" 
											style="display: block; width: 100%; cursor: pointer;"
											id="bt_editar"	
											type="button" 
											onClick="editTipoServicio('<s:property value="tipoServicioId"/>')">
											Editar
										</button>	
										<input type="hidden" id="editId" name="editId" value="">
									</td>			
								</tr>								
								</s:iterator>
							</tbody>
						</table>
					</div>
					<br>
		    		<br>
				</div>	
				<br>				
			</div>
			<br>
			<div class="secBotones">			
				<button class="botonRosaM" id="bt_guardar"	type="button" onClick="nuevoTipoServicio()">Nuevo</button>			
			</div>
		</s:form>
	</div>	
</body>
</html>