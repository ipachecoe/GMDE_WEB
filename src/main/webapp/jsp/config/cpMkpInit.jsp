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
			</script>
	
	<script type="text/javascript">

		document.addEventListener("DOMContentLoaded", function(){
    
	        var inputPage = document.getElementById("page");
			var inputTotalPage = document.getElementById("totalpage");
	        
	        if(!inputPage.value){
	            inputPage.value = 1;
	        }
	        page =inputPage.value;
	        document.getElementById("navPage").innerHTML = inputPage.value + "/" + inputTotalPage.value
	
		});

		$(document).ready(function() {
			$('#forma').on('keyup keypress', function(e) {
				var keyCode = e.keyCode || e.which;
				if (keyCode === 13) {	
					e.preventDefault();
					return false;
				}
			});
		});	
		
		function operacion(op) {
		    if (op == 'N') {
		        $(".loader").fadeIn();
		        document.getElementById('form_cpAc').action = "mkpcp-nuevoCP.action";
		        document.getElementById('form_cpAc').submit();
		        $(".loader").fadeOut("slow");
		    }

		    if (op == 'LOAD') {
		        $(".loader").fadeIn();

		        // Verificar si se ha seleccionado un archivo antes de enviar
		        const fileInput = document.getElementById('file_1');
		        if (!fileInput.files || fileInput.files.length === 0) {
		            alert("Por favor selecciona un archivo primero.");
		            $(".loader").fadeOut("slow");
		            return;
		        }

		        // Enviar el formulario espec�fico de archivos (form_upload)
		        document.getElementById('form_upload').submit();
		    }
		}



		function applyFilters() {
			var form = document.getElementById('form_cpAc');
			document.getElementById('page').value = 1; // Reinicia la página a 1 al aplicar filtros
			form.submit(); // Envía el formulario para aplicar los filtros
			$(".loader").fadeIn();
}
		

    function nextPage(){
		var form = document.getElementById('form_cpAc');
    	document.getElementById('page').value = parseInt(document.getElementById('page').value) + 1;
		form.submit(); // Envía el formulario para la siguiente página
        $(".loader").fadeIn();
     
    }
    function beforePage(){
		var form = document.getElementById('form_cpAc');
		document.getElementById('page').value = parseInt(document.getElementById('page').value) - 1;
		form.submit(); // Envía el formulario para la página anterior
		$(".loader").fadeIn();
    }
    
   
	</script>
	
	<style>
	
	@media screen and (max-device-width: 767px) {
	
		td:nth-of-type(1):before { content: "CP"; }
		td:nth-of-type(2):before { content: "Asentamiento"; }
		td:nth-of-type(3):before { content: "Municipio"; }
		td:nth-of-type(4):before { content: "Ciudad"; }
		td:nth-of-type(5):before { content: "Estado"; }
		td:nth-of-type(6):before { content: "Pa&iacute;s"; }
	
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
					<li class="tituloDesktopRosa">CP MKP</li>
				</ul>
			</div>
		
			<div class="botonGris02M">Configuraci&oacute;n de CP MKP</div>
		
			<!-- notificaciones -->
				<s:if test="getFieldErrors().get('OK') != null">
				<div class="cuadroVerde" id="mi_msj_ok">	<p><s:text name="getFieldErrors().get('OK')"> </s:text>
				</p><img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');">
			    </div>
			</s:if>
				
			<s:if test="getFieldErrors().get('errors') != null">
				<div class="cuadroRojo" id="mi_msj_err"> 
				<p><s:text name="getFieldErrors().get('errors')"></s:text></p> <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');"></div>
			</s:if>
			
			
			
	<s:form  id="form_cpAc" action="mkpcp-initCP"  namespace="/Config" onsubmit="showLoader();" method="post"> 
		<!-- action="mkpcp-cpAcGetAll" -->
			<div class="area2">
				<div class="botonGris02">Configuraci&oacute;n de CP MKP</div>
				<div class="obliga"><span>* Datos obligatorios</span></div>
						
				<div class="fondoForm">
		    		<br/>
		    		<br/>
		    		<div id="secTabla" class="capaTablaResp">
						<table id="genericTable" role="table" class="tablaResp">
							<thead role="rowgroup">
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">CP</th>
									<th role="columnheader">Asentamiento</th>
									<th role="columnheader">Municipio</th>
									<th role="columnheader">Ciudad</th>
									<th role="columnheader">Estado</th>
									<th role="columnheader">Pa&iacute;s</th>
								</tr>
								<tr role="row" class="leyendaPagsD">
									<th role="columnheader">
									<input id="cp_filtro" type="text" name="cp_filtro" class="campoFiltro" 	maxlength="5"  onkeypress="return handleKeyPress(event);" oninput="myMaxLength(this,5);"  value="${cp_filtro}" />
									</th>
									<th role="columnheader"></th>
									<th role="columnheader">
									<input id="minicipio_filtro" name="municipio_filtro" type="text"  class="campoFiltro" maxlength="40"  onkeypress="if(event.keyCode === 13) { applyFilters(); }" onkeyup="functionValidaSinEspecial(this.id)"   oninput="myMaxLength(this,40);" value="${municipio_filtro}"/>									
									</th>
									<th role="columnheader">
									<input id="ciudad_filtro" name="ciudad_filtro" type="text"  class="campoFiltro" maxlength="100"  onkeypress="if(event.keyCode === 13) { applyFilters(); }" onkeyup="functionValidaSinEspecial(this.id)"  oninput="myMaxLength(this,100);" value="${ciudad_filtro}" />									
									</th>
									<th role="columnheader">
									<input id="estado_filtro" name="estado_filtro" type="text"  class="campoFiltro" maxlength="100" onkeypress="if(event.keyCode === 13) { applyFilters(); }"  onkeyup="functionValidaSinEspecial(this.id)"  oninput="myMaxLength(this,100);" value="${estado_filtro}"/>									
									</th>
									<th role="columnheader"></th>
								</tr>
							</thead>
							<tbody role="rowgroup">
							<s:iterator value="listCp">  
								<tr role="row" class="renglonRegistro">
									<td role="cell" class="renglonCelda">
									<s:a class="lt13rosa" action="mkpcp-cpGet.action">
									 <s:property value="cpID"/>	
								 	 <s:param name="cp.cpID" value="cpID" />
									</s:a>
									</td>
									<td role="cell" class="renglonCelda"> <s:property value="cpAsentamiento"/></td>
									<td role="cell" class="renglonCelda"> <s:property value="cpMunicipio"/></td>
									<td role="cell" class="renglonCelda"> <s:property value="cpCiudad"/></td>
									<td role="cell" class="renglonCelda"> <s:property value="cpEstado"/></td>
									<td role="cell" class="renglonCelda"> <s:property value="cpPais"/></td>
								</tr>							
								</s:iterator>
							</tbody>
						</table>
						</div>
					<br/><br/>

					<!-- Navegación de Paginación -->
					<div class="auditPagginator">
						<input type="hidden" id="page" name="page" value="${page != null ? page : 1}"/>
						<input type="hidden" id="totalpage" name="totalpage" value="${totalPages}"/>
						<div id="wrapper">  
						<s:if test="page > 1">
							<div id="navBefore"><img src="${pageContext.request.contextPath}/img/navbefore.png" onclick="beforePage()"></div>	
						</s:if>

						<div id="navPage"></div>
						<!-- <div><span>P&aacute;gina ${page} de ${totalPages}</span></div> -->

						<s:if test="page < totalPages">
							<div id="navNext"><img src="${pageContext.request.contextPath}/img/navnext.png" onclick="nextPage()"></div>
						</s:if>
						</div>
					</div>
					
				</div>		
				<br>			
			</div>
			
			<br/>
			
			<div class="secBotones">
				<!--button class="botonGris03RegresaM" id="cancelar" type="button" onclick="atras('algo');">Cancelar</button-->
				<s:if test="privAll == true">
				<button class="botonRosaM" id="bt_nuevo" type="button" onclick="operacion('N');">Nuevo</button>
				</s:if>
				 <s:elseif test="privCreate == true">			
						<button class="botonRosaM" id="benviar" type="button" onclick=" operacion('N');">Nuevo</button>
						<button class="botonRosaM" type="button" id="bt_Cargar"  onClick="operacion('LOAD');"> Cargar </button>	
				</s:elseif>

				<button class="botonRosaM"  id="bsearch" type="button" onclick="applyFilters()"> Buscar</button>
				<button class="botonRosaM" type="button" id="bt_Cargar"  onClick="operacion('LOAD');"> Cargar </button>
			</div>				
	</s:form>
		<div class="secBotones">
			<s:if test="privAll == true || privUpdate == true">
				<s:form id="form_upload" action="mkpcp-loadCP" namespace="/Config"
					onsubmit="showLoader();" method="post"
					enctype="multipart/form-data">

					<div class="secFile">
						<div class="inpFile">
							<p id="inputval">Selecciona un archivo</p>
							<label for="file_1"> <img
								src="${pageContext.request.contextPath}/img/iconFolder.png" />
							</label> <input id="file_1" class="upload" type="file" name="fileCp"
								accept=".csv">
						</div>

					</div>
				</s:form>
			</s:if>

		</div>
	</div>
	<script type="text/javascript">
		$('#file_1').on('change', function() {
			$('#inputval').text($(this).val());
		});
	</script>
	</body>
</html>