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
	<script type="text/javascript">
		$(window).load(function() {
		    $(".loader").fadeOut("slow");
		});
		function setTimeClick(){
			  console.log("Entra");
			  setTimeout(hideLoader, 10000);
		  };		
		function hideLoader(){
			console.log("EntraHidden");
			$(".loader").fadeOut("slow");
		}
		function obtenerCentros3PL(){
			$(".loader").fadeIn();
			document.getElementById('form_upload').action = "${pageContext.request.contextPath}/Indicadores/report-obtenerCentros3PL.action?regreso=consultaGuia";
			document.getElementById('form_upload').submit();
		}
	</script>
	
	<style>
	
	@media screen and (max-device-width: 767px) {
	
		td:nth-of-type(1):before { content: "3PL"; }
		td:nth-of-type(2):before { content: "Tipo"; }
		td:nth-of-type(3):before { content: "Enero"; }
		td:nth-of-type(4):before { content: "Febrero"; }
		td:nth-of-type(5):before { content: "Diciembre"; }
		td:nth-of-type(6):before { content: "Pendientes"; }
	}
	.input__row{
	  margin-top: 10px;  
	}
	.upload {
	  display: none;
	}
	.uploader {
	  border: 1px solid #ccc;
	  width: 300px;
	  position: relative;
	  height: 30px;
	  display: flex;
	}
	.uploader .input-value{
	  width: 250px;
	  padding: 5px;
	  overflow: hidden;
	  text-overflow: ellipsis;
	  line-height: 25px;
	  font-family: sans-serif;
	  font-size: 19px;
	}
	.uploader label {
	  cursor: pointer;
	  margin: 0;
	  width: 30px;
	  height: 30px;
	  position: absolute;
	  right: 0;
	  background: #E10098 url('../img/iconFolder.png') no-repeat center;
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
				<li>Configurar<li>
				<li>&nbsp;&gt;&nbsp;</li>
				<li class="tituloDesktopRosa">Reportes 4PL</li>
			</ul>
		</div>	
		
		<div class="botonGris02M">Reportes 4PL</div>

		<!-- notificaciones -->
		<s:if test="getFieldErrors().get('errors') != null">
			<div class="cuadroRojo" id="mi_msj_err"> <p><s:text name="getFieldErrors().get('errors')"></s:text></p>
			<img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');"></div>
		</s:if>
		<s:if test="getFieldErrors().get('ok') != null">
			<div class="cuadroVerde" id="mi_msj_ok"> <p><s:text name="getFieldErrors().get('ok')"></s:text></p>
			<img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');"></div>
		</s:if>
		<s:if test="getFieldErrors().get('warning') != null">
			<div class="cuadroAmarillo" id="mi_msj_war"> <p><s:text name="getFieldErrors().get('warning')"></s:text></p>
			<img src="${pageContext.request.contextPath}/img/liv-close-amaM.png" onclick="cerrar('mi_msj_war');"></div>
		</s:if>		
			
		<s:form id="form_upload" action="report-execReport" namespace="/Indicadores" onsubmit="showLoader();" method="post" enctype="multipart/form-data">
			<div class="botonGris02">Reportes 4PL</div>						
		
			<div class="area2">
				<div class="obliga">
					<span>* Datos obligatorios</span>
				</div>
				<div class="fondoForm">					
					<br>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Fecha:</li>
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
						<li class="lt14ngro">Centro:</li>
						<li class="rformaTexto">
							<input type="text" id="_milista" class="campo" name="strIdCompuesto" autocomplete="off"
								value="${strIdCompuesto}" list="_centros" placeholder="-- SELECCIONA --">
							<datalist id="_centros">
								<s:iterator id="lcen" value="#session.SESION_CENTROS" status="i">
									<option value="<s:text name="#lcen.centroEmpresa"/>,<s:text name="#lcen.centroNombre"/>" >
								</s:iterator>
							</datalist>								
						</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_centroId') != null">
								<s:property value="getFieldErrors().get('err_centroId')[0]" />
							</s:if></li>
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
						<li class="lt14ngro"><span class="lt13rojo">*</span>Estatus:</li>
						<li class="rformaTexto">
							<%-- <s:checkboxlist id="_milistaest" name="strEstatus" list="#attr.SESION_LIST_ESTATUS" 
							listKey="estatusEntLiv" listValue="estatusEntLiv" cssClass="campoRadio"/> --%>
							<s:select id="_milistaest" name="strEstatus" list="#attr.SESION_LIST_ESTATUS" 
							listKey="estatusEntLiv" listValue="estatusEntLiv" multiple="true"/>
						</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_estatusId') != null">
								<s:property value="getFieldErrors().get('err_estatusId')[0]" />
							</s:if></li>
					</ul>						
					<ul class="renglonForma">
						<li class="lt14ngro">&nbsp;</li>
						<li class="rformaTexto"><nobr>
								<input type="radio" name="bTipo" class="campoRadio" value="false" checked />									
								Gu&iacute;as de Entrega
							</nobr></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro">&nbsp;</li>
						<li class="rformaTexto"><nobr>
								<input type="radio" name="bTipo" class="campoRadio" value="true" />
								Contragu&iacute;as
							</nobr>								
							</li>
					</ul>
					<ul class="renglonForma">											
						<div class="input__row uploader">
							<span class="lt13rojo">*</span>
							<div id="inputval" class="input-value">Selecciona un archivo</div>						  	
						  	<label for="file_1"></label>
						  	<input id="file_1" class="upload" type="file" name="fileUpload" accept=".csv">
						</div>	
						<li class="lt13rojo"><s:if test="getFieldErrors().get('err_file') != null">
								<s:property value="getFieldErrors().get('err_file')[0]" />
							</s:if></li>											
					</ul>				
					<br>
				</div>
				<br>
			</div>
			<br>			
			<div class="secBotones">
					<button class="botonGris03DescargaM" onclick="setTimeClick()" type="submit" name="type" value="rgeneradas" id="bt_downCrt">Descargar Generadas</button>
					<button class="botonGris03DescargaM" onclick="setTimeClick()" type="submit" name="type" value="restatus" id="bt_downEst">Descargar Estatus</button>
					<button class="botonRosaM" type="submit" name="type" value="sguia" id="bt_reenviaG">Reenviar Gu&iacute;a</button>
					<button class="botonRosaM" type="submit" name="type" value="sestatus" id="bt_reenviaE">Reenviar Estatus</button>
					<button class="botonRosaM" type="submit" name="type" value="sestatusGmd" id="bt_reenviaE">Carga Estatus GMD</button>					
					<s:if test="isAdmin()">
                    	<button class="botonRosaM" type="submit" name="type" value="scapacidades" id="bt_reenviaE">Carga Capacidad</button>
                    </s:if>
				</div>
		</s:form>
		<br>
		<br>
		<br>
		<div class="area2">	
			<br>
			<div class="fondoForm">	
				<!--<s:textarea rows="30" class="fondoForm" disabled="true" value="%{strLog.toString()}"></s:textarea>-->
                <div class="fondoForm, reportLog">
                    <s:property value="strLog" escapeHtml="false" />
                </div>
			</div>		
			<br>	
		</div>
	</div>
	
	<script type="text/javascript">
	$('#file_1').on('change',function(){
		   $('#inputval').text( $(this).val());
		 });	
	</script>

</body>
</html>