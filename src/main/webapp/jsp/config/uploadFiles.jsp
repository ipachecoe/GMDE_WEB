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
	$(window).load(function() {
		$(".loader").fadeOut("slow");
	});
	
</script>

<style>
@media screen and (max-device-width: 767px) {
	/* 		td:nth-of-type(1):before { content: "3PL"; } */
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
	
	<div class="area">

		<!-- titulo desktop -->
		<div class="lt11grisD">
			<ul class="tituloDesktop">
				<li>Configurar
				<li>
				<li>&nbsp;&gt;&nbsp;</li>
				<li class="tituloDesktopRosa">Carga de Archivos</li>
			</ul>
		</div>

		<div class="botonGris02M">Carga de Archivos</div>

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

		<s:form id="form_upload" action="updaload-upFile" namespace="/Config"
			onsubmit="showLoader();" method="post" enctype="multipart/form-data">
			<div class="botonGris02">Carga de Archivos</div>						
			
			<div class="area2">
				<div class="obliga">
					<span>* Datos obligatorios</span>
				</div>
				<div class="fondoForm">
					<br>
					<ul class="renglonForma">											
						<div class="input__row uploader">
							<span class="lt13rojo">*</span>
							<div id="inputval" class="input-value">Selecciona un archivo</div>						  	
						  	<label for="file_1"></label>
						  	<input id="file_1" class="upload" type="file" name="fileUpload" accept=".csv">
						</div>												
					</ul>
					<ul class="renglonForma">
						<li class="rformaTexto">
							<nobr>
								<input type="radio" name="intFileSel" class="campoRadio" value="1" checked/> IATAS - Zonas
							</nobr>
						</li>
					</ul>
					<ul class="renglonForma">
						<li class="rformaTexto">
							<nobr>
								<input type="radio" name="intFileSel" class="campoRadio" value="2"/> Rotulado
							</nobr>
						</li>
					</ul>
					<ul class="renglonForma">
						<li class="rformaTexto">
							<nobr>
								<input type="radio" name="intFileSel" class="campoRadio" value="3" /> Zonas - Precio
							</nobr>
						</li>
					</ul>					
					<br>
				</div>
				<br>
			</div>
			<br>
			<div class="secBotones">
				<s:submit value="Subir Archivo" name="submit" cssClass="botonRosaM" />
			</div>
		</s:form>
	</div>

	<script type="text/javascript">
	$('#file_1').on('change',function(){
		   $('#inputval').text( $(this).val());
		 });
	</script>

</body>
</html>