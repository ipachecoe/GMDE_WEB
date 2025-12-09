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
		<link rel="stylesheet" href="${pageContext.request.contextPath}/css/desktop.css"
			media="(min-device-width:768px)">
		<link rel="stylesheet" href="${pageContext.request.contextPath}/css/fonts.css">

		<meta name="viewport" content="width=device-width, initial-scale=1.0,user-scalable=no">

		<script type="text/javascript" src="${pageContext.request.contextPath}/js/util.js"></script>
		<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>
		<script type="text/javascript">
			$(window).load(function () {
				$(".loader").fadeOut("slow");
			});
			$(document).ready(function () {
				document.getElementById('_milista').addEventListener('blur', function () {
					$(".loader").fadeIn();
					document.getElementById('form_red').action = 'tarifa-redGetCentro.action';
					document.getElementById('form_red').submit();
					$(".loader").fadeOut("slow");
				});
			});
			function obtenerCentros3PL() {
				$(".loader").fadeIn();
				document.getElementById('form_red').action = "${pageContext.request.contextPath}/Config/tarifa-initRed.action";
				document.getElementById('form_red').submit();
			}

			var valorEjemplo = 2;
			
		</script>
		<script type="text/javascript">


			//function getTarifas() {
			//	$(".loader").fadeIn();
			//	document.getElementById('form_red').action = 'tarifa-redGetCentro.action';
			//	document.getElementById('form_red').submit();
			//	$(".loader").fadeOut("slow");

			//	}

			function operacion(op) {
				if (op == 'N') {
					$(".loader").fadeIn();
					document.getElementById('form_red').action = "tarifa-nuevoTarifa.action";
					document.getElementById('form_red').enctype = "";
					document.getElementById('form_red').submit();

				}


				if (op == 'UP') {
					$(".loader").fadeIn();
					document.getElementById('form_red').action = "tarifa-centro3plPrioridadceroAll.action";
					document.getElementById('form_red').enctype = "";
					document.getElementById('form_red').submit();

				}


				if (op == 'HA') {
					$(".loader").fadeIn();
					document.getElementById('form_red').action = "tarifa-habilitarPrioridadCero.action";
					document.getElementById('form_red').enctype = "";
					document.getElementById('form_red').submit();

				}

				if (op == 'AC') {
					$(".loader").fadeIn();
					document.getElementById('form_red').action = "tarifa-actualizarRed.action";
					document.getElementById('form_red').enctype = "multipart/form-data";
					document.getElementById('form_red').submit();
				}

				if (op == 'EV') {
					$(".loader").fadeIn();
					document.getElementById('form_red').action = "tarifa-initAuditionTarifa.action";
					document.getElementById('form_red').enctype = "multipart/form-data";
					document.getElementById('form_red').submit();
				}
			}

			//function previewFile(input, idLabel){
	        //    var filename = $('input[type=file]').val().split('\\').pop();

	        //    if(filename){
		    //        $("#"+idLabel).html(filename);
	        //    }
	       // }
			function previewFile(input, idLabel) {
			    // Obtener nombre del archivo
			    var filename = $(input).val().split('\\').pop();
			
			    if (filename) {
			        // Convertir a minúsculas por seguridad
			        var lowerFileName = filename.toLowerCase();
			
			        // Validar extensión
			        if (!lowerFileName.endsWith(".csv")) {
			            alert("Por favor selecciona un archivo con formato .csv");
			            $(input).val(''); // Limpia el input
			            $("#" + idLabel).html("Archivo inválido");
			            return;
			        }
			
			        // Si es CSV, mostrar el nombre del archivo
			        $("#" + idLabel).html(filename);
			    } else {
			        $("#" + idLabel).html("No se seleccionó ningún archivo");
			    }
		}
			   
			
			
		</script>

		<style>
			@media screen and (max-device-width: 767px) {
				td:nth-of-type(1):before {
					content: "CP Destino";
				}
		
				td:nth-of-type(2):before {
					content: "3PL";
				}
		
				td:nth-of-type(3):before {
					content: "Prioridad";
				}
		
				td:nth-of-type(4):before {
					content: "Tarifa";
				}
		
				td:nth-of-type(5):before {
					content: "Editar";
				}
			}
		
			.radio-label {
				display: inline-block;
				vertical-align: top;
				margin-right: 3%;
			}
		
			.radio-input {
				display: inline-block;
				vertical-align: top;
			}
		</style>

	</head>

	<body>
		<div class="loader"></div>
		<%@include file="/jsp/menu.jsp" %>



			<!--section id="content" -->

			<div class="area">

				<!-- titulo desktop -->
				<div class="lt11grisD">
					<ul class="tituloDesktop">
						<li>Configurar
						<li>
						<li>&nbsp;&gt;&nbsp;</li>
						<li class="tituloDesktopRosa">Red</li>
					</ul>
				</div>

				<div class="botonGris02M">Configuraci&oacute;n de Red</div>

				<!-- notificaciones -->
				<s:if test="getFieldErrors().get('OK') != null">
					<div class="cuadroVerde" id="mi_msj_ok">
						<p>
							<s:text name="getFieldErrors().get('OK')"> </s:text>
						</p><img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png"
							onclick="cerrar('mi_msj_ok');">
					</div>
				</s:if>

				<s:if test="getFieldErrors().get('errors') != null">
					<div class="cuadroRojo" id="mi_msj_err">
						<p>
							<s:text name="getFieldErrors().get('errors')"></s:text>
						</p>
						<img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png"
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


				<s:form id="form_red" action="tarifa-initRed" namespace="/Config" onsubmit="showLoader();"
					method="post">
					<div class="area2">
						<div class="botonGris02">Configuraci&oacute;n de Red</div>
						<div class="obliga"><span>* Datos obligatorios</span></div>


						<div class="fondoForm">
							<br>		
							<ul class="renglonForma">
								<li class="lt14ngro"><span class="lt13rojo">*</span>Tipo de Red:</li>
								<li class="lt14ngroRed">
									<!--<s:if test="tarifa.tipoRed.equals(\"0\")">
									<input type="radio" class="radio-input" name="tarifa.tipoRed" id="tipoRed" value="0" checked="checked" /><label class="radio-label">Estandar</label>
									<input type="radio" class="radio-input" name="tarifa.tipoRed" id="tipoRed" value="1" /><label class="radio-label">Geolocalizados</label> 
								</s:if>
								<s:elseif test="tarifa.tipoRed.equals(\"1\")">
									<input type="radio" class="radio-input" name="tarifa.tipoRed" id="tipoRed" value="0" /><label class="radio-label">Estandar</label>
									<input type="radio" class="radio-input" name="tarifa.tipoRed" id="tipoRed" value="1" checked="checked"/><label class="radio-label">Geolocalizados</label> 
								</s:elseif>
								<s:else>
									<input type="radio" class="radio-input" name="tarifa.tipoRed" id="tipoRed" value="0" /><label class="radio-label">Estandar</label>
									<input type="radio" class="radio-input" name="tarifa.tipoRed" id="tipoRed" value="1"/><label class="radio-label">Geolocalizados</label> 
								</s:else> -->
								<s:select name="tarifa.tipoRed" id="tipoRed" cssClass="campo" headerKey=""
																list="#{'0':'Estandar', '1':'Geolocalizados'}"
																value="tarifa.tipoRed" />
								</li>								
								<li class="lt13rojo">
									<s:if test="getFieldErrors().get('err_tipoRed) != null">
										<s:property value="getFieldErrors().get('err_tipoRed')[0]" />
										<script>document.getElementById('tipoRed').focus();</script>
									</s:if>
								</li>								
							</ul>					
							<s:if test="isAdmin()">
								<ul class="renglonForma">
									<li class="lt14ngro"><span class="lt13rojo">*</span>Empresa:</li>
									<li class="rformaTexto">
										<s:select name="empresa" id="empresaID" cssClass="campo"
											headerValue="-- SELECCIONA --" list="#session.SESION_EMPRESAS"
											listKey="empresaId" listValue="empresaNom" headerKey=""
											onchange="obtenerCentros3PL();" />

									</li>
									<li class="lt13rojo">
										<s:if test="getFieldErrors().get('err_empresaID') != null">
											<s:property value="getFieldErrors().get('err_empresaID')[0]" />
											<script>document.getElementById('empresaID').focus();</script>
										</s:if>
									</li>
								</ul>
							</s:if>

							<ul class="renglonForma">
								<li class="lt14ngro"><span class="lt13rojo">*</span>Centro:</li>
								<li class="rformaTexto">
									<input type="text" id="_milista" class="campo" name="strIdCompuesto"
										autocomplete="off" value="${strIdCompuesto}" list="_centros"
										placeholder="-- SELECCIONA --">
									<datalist id="_centros">
										<s:iterator id="lcen" value="%{#attr.SESION_LIST_CENTER}" status="i">
											<option value="<s:text name="#lcen.centroEmpresa"/>,<s:text name="#lcen.centroNombre"/>" >											
										</s:iterator>
									</datalist>
								</li>
								<li class="lt13rojo">
									<s:if test="getFieldErrors().get('err_centroId') != null">
										<s:property value="getFieldErrors().get('err_centroId')[0]" />
									</s:if>
								</li>
							</ul>
							<ul class="renglonForma">
								<li class="lt14ngro"><span class="lt13rojo">*</span>3PL:</li>
								<li class="rformaTexto">

									<s:select name="centro3plEstatsu" id="_centroId_3pl" cssClass="campo"
										list="Centros3PLDes" listKey="Key" listValue="Value" headerKey=""
										headerValue="-- SELECCIONAR --" />


								</li>
								<li class="lt13rojo">
									<s:if test="getFieldErrors().get('err_centroId_3pl') != null">
										<s:property value="getFieldErrors().get('err_centroId_3pl')[0]" />
										<script>document.getElementById('_centroId_3pl').focus();</script>
									</s:if>
								</li>
							</ul>						
							
							<br><br>
							<div id="secTabla" class="capaTablaResp">
								<table role="table" id="genericTable" class="tablaResp">
									<thead role="rowgroup">
										<tr role="row" class="leyendaPagsD">
											<!--  	<th role="columnheader">Centro</th>  -->
											<th role="columnheader">CP Destino</th>
											<th role="columnheader">3PL</th>
											<th role="columnheader">Prioridad</th>
											<th role="columnheader">MicroZona</th>
											<th role="columnheader">Loc. Entrega</th>
											<th role="columnheader">Tarifa</th>
											<th role="columnheader">Editar</th>
										</tr>
										<tr role="row" class="leyendaPagsD">
											<th role="columnheader"><input type="text" id="cpDestino_fitro"
													class="campo" maxlength="5" onkeypress="return onlyNumbers(event);"
													onkeyup="FunctionFiltro(0, this.id)"
													oninput="myMaxLength(this,5);" /></th>
											<th role="columnheader"><input type="text" id="_3pl_filtro"
													class="campoFiltro" maxlength="4"
													onkeyup="FunctionFiltro(1, this.id)" oninput="myMaxLength(this,4);"
													onkeypress="return onlyAlfaNumerics(event);" /></th>
											<th role="columnheader"></th>
											<th role="columnheader"></th>
											<th role="columnheader"></th>
											<th role="columnheader"></th>
											<th role="columnheader"></th>
										</tr>
									</thead>
									<tbody role="rowgroup">
										<s:iterator value="tarifa_Centros">

											<tr role="row" class="renglonRegistro">

												<td role="cell" class="renglonCelda">
													<s:property value="cpIdDes" /> -
													<s:property value="cpAsent" />

												</td>
												<td role="cell" class="renglonCelda">
													<s:property value="_3PLId" /> -
													<s:property value="plNombre" />

												</td>
												<td role="cell" class="renglonCelda">
													<s:property value="prioridad" />
												</td>
												<td role="cell" class="renglonCelda">
													<s:property value="microzona" />
												</td>
												<td role="cell" class="renglonCelda">
													<s:property value="locEntrega" />
												</td>
												<td role="cell" class="renglonCelda">
													<s:property value="tarifaCosto" />
												</td>

												<td role="cell" class="renglonCelda">
													<s:a class="lt13rosa" action="tarifa-tarifaGet.action">
														Editar
														<s:param name="tarifa.centroId" value="centroId" />
														<s:param name="tarifa.centroEmpresa" value="centroEmpresa" />
														<s:param name="tarifa.centroNombre" value="centroNombre" />
														<s:param name="tarifa.prioridad" value="prioridad" />
														<s:param name="tarifa.microzona" value="microzona" />
														<s:param name="tarifa.locEntrega" value="locEntrega" />
														<s:param name="tarifa.tarifaCosto" value="tarifaCosto" />
														<s:param name="tarifa._3PLId" value="_3PLId" />
														<s:param name="tarifa.cpIdDes" value="cpIdDes" />
														<s:param name="tarifa.tipoRed" value="tarifa.tipoRed" />
														<s:param name="empresa" value="empresa" />
													</s:a>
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
						<s:if test="privAll == true || privCreate == true">
							<button class="botonRosaM" id="benviar" type="button"
								onclick="operacion('N');">Nuevo</button>
							<button class="botonGris03DescargaM" id="bt_actualizar" type="button"
								onClick="operacion('UP');">Deshabilitar</button>
							<button class="botonGris03DescargaM" id="bt_habilitar" type="button"
								onClick="operacion('HA');">Habilitar</button>
							<button class="botonRosaM" id="bt_eventos" type="button"
								onClick="operacion('EV');">Eventos</button>
						</s:if>
						<s:if test="privAll == true || privUpdate == true">
							<button class="botonRosaM" id="bt_actualizar" type="button"
								onClick="operacion('AC');">
								Actualizar
							</button>
						</s:if>
					</div>
					<br>
					<div class="secFile">
						<s:if test="privAll == true || privUpdate == true">
							<div class="inpFile">
								<p id="lblFileUpload">
							    	Selecciona un archivo
							    </p>
								<label for="fileUpload">
								    <img  src="${pageContext.request.contextPath}/img/iconFolder.png"/>
								</label>
								<s:file name="fileRed" onchange="previewFile(this, 'lblFileUpload')" id="fileUpload"/>
							</div>
						</s:if>
					</div>
				</s:form>
			</div>




	</body>

	</html>