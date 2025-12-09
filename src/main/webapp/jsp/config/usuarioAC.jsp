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
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>    
			<script type="text/javascript">
			$(window).load(function() {
				$(".loader").fadeOut("slow");
			});
			</script>

<script type="text/javascript">
	function seleccionar(placas, descripcion){
		document.getElementById("_placas").value = placas;
		document.getElementById("_descripcion").value = descripcion;
		$(".loader").fadeIn();
		document.getElementById('form_usuarios').action = "usuario-vehiculoSelect.action";
		document.getElementById('form_usuarios').submit();
		$(".loader").fadeOut("slow");
	}
	function llenaDatos(placas, descripcion){
		document.getElementById("_placas").value = placas;
		document.getElementById("_descripcion").value = descripcion;
	}
	function eliminaVehiculo(placas, descripcion){
		document.getElementById("_placas").value = placas;
		document.getElementById("_descripcion").value = descripcion;
		$(".loader").fadeIn();
		document.getElementById('form_usuarios').action = "usuario-vehiculoDelete.action";
		document.getElementById('form_usuarios').submit();
		$(".loader").fadeOut("slow");
	}
	function operacion(op) {
		if (op == 'D') {
			$(".loader").fadeIn();
			document.getElementById('form_usuarios').action = "usuario-usuarioDelet.action";
			document.getElementById('form_usuarios').submit();
			$(".loader").fadeOut("slow");
		}

		if (op == 'U') {
			$(".loader").fadeIn();
			document.getElementById('form_usuarios').action = "usuario-usuarioUpdate.action";
			document.getElementById('form_usuarios').submit();
			$(".loader").fadeOut("slow");
		}

        if (op == 'E') {
            $(".loader").fadeIn();
            document.getElementById('form_usuarios').action = "usuario-usuarioEvent.action";
            document.getElementById('form_usuarios').submit();
            $(".loader").fadeOut("slow");
        }

		if (op == 'R') {
			$(".loader").fadeIn();
			document.getElementById('form_usuarios').action = "usuario-resrPassword.action";
			document.getElementById('form_usuarios').submit();
			$(".loader").fadeOut("slow");
		}
		if (op == 'G') {
			$(".loader").fadeIn();
			document.getElementById('form_usuarios').action = "usuario-usuariorAdd.action";
			document.getElementById('form_usuarios').submit();
			$(".loader").fadeOut("slow");
		}
		
		if (op == 'EM') {
			$(".loader").fadeIn();
			document.getElementById('form_usuarios').action = "usuario-centroEmpresa.action";
			document.getElementById('form_usuarios').submit();
			$(".loader").fadeOut("slow");
		}

		if (op == 'VG') {
			$(".loader").fadeIn();
			document.getElementById('form_usuarios').action = "usuario-vehiculoAddUpdate.action";
			document.getElementById('form_usuarios').submit();
			$(".loader").fadeOut("slow");
		}
	}
</script>


</head>
<body>
<div class="loader"></div>
	<%@include file="/jsp/menu.jsp"%>

	<!--section id="content" -->

	<div class="area">

		<!-- titulo desktop -->
		<div class="lt11grisD">
			<ul class="tituloDesktop">
				<li>Configurar
				<li>
				<li>&nbsp;&gt;&nbsp;</li>
				<li class="tituloDesktopRosa">Usuario</li>
			</ul>
		</div>

		<div class="botonGris02M">Configuraci&oacute;n de Usuario</div>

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

		<s:form id="form_usuarios" namespace="/Config"
			action="usuario-usuariorAdd" onsubmit="showLoader();" method="post">

			<div class="area2">
				<div class="botonGris02">Configuraci&oacute;n de Usuario</div>
				<div class="obliga">
					<span>* Datos obligatorios</span>
				</div>

				<div class="fondoForm">
					<br />

					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Usuario:</li>

						<s:if test="bt_mostrar == true">
							<li class="rformaTexto">
							<input type="text" id="_usuarioId"
								readonly="readonly" name="usuarioAction.usuarioId"
								value="${usuarioAction.usuarioId}" class="campo" maxlength="20"
								onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
								oninput="myMaxLength(this,20);"
								onkeypress="return onlyAlfaNumerics(event);" />
							</li>
							<li class="lt13rojo"><s:if
									test="getFieldErrors().get('err_usuarioId') != null">
									<s:property value="getFieldErrors().get('err_usuarioId')[0]" />
									<script>
										document.getElementById('_usuarioId')
												.focus();
									</script>
								</s:if></li>


						</s:if>
						<s:else>

							<li class="rformaTexto"><input type="text" id="_usuarioId"
								name="usuarioAction.usuarioId" value="${usuarioAction.usuarioId}"
								class="campo" maxlength="20"
								onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
								oninput="myMaxLength(this,20);"
								onkeypress="return onlyAlfaNumerics(event);" /></li>
							<li class="lt13rojo"><s:if
									test="getFieldErrors().get('err_usuarioId') != null">
									<s:property value="getFieldErrors().get('err_usuarioId')[0]" />
									<script>
										document.getElementById('_usuarioId')
												.focus();
									</script>
								</s:if></li>
						</s:else>


					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Empresa:</li>
						<li class="rformaTexto">
							<s:if test="bt_mostrar == true">
								<input type="text" 	id="_centroEmpresa" name="usuarioAction.centroEmpName" readonly="readonly"
									value="${usuarioAction.centroEmpName}" class="campo" maxlength="40"
									onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
									oninput="myMaxLength(this,40);"
									onkeypress="return onlyAlfaNumerics(event);" />	
								<s:param name="usuarioAction.centroEmpresa" value="centroEmpresa" />
							</s:if>
							<s:else>							
								<s:select name="usuarioAction.centroEmpresa" id="_centroEmpresa" class="campo"
									list="listEmpresa" listKey="empresaId" listValue="empresaNom"
									headerKey="" headerValue="-- SELECCIONAR --" onchange="operacion('EM')" />
							</s:else>
					 </li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_centroEmpresa') != null">
								<s:property value="getFieldErrors().get('err_centroEmpresa')[0]" />
								<script>
									document.getElementById('_centroEmpresa')
											.focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Nombre:</li>
						<li class="rformaTexto"><input type="text"
							id="_usuarioNombre" name="usuarioAction.usuarioNombre"
							value="${usuarioAction.usuarioNombre}" class="campo" maxlength="40"
							onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);"
							onkeypress="return onlyAlfaNumerics(event);" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_usuarioNombre') != null">
								<s:property value="getFieldErrors().get('err_usuarioNombre')[0]" />
								<script>
									document.getElementById('_usuarioNombre')
											.focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Correo:</li>
						<li class="rformaTexto"><input type="text"
							id="_usuarioCorreo" name="usuarioAction.usuarioCorreo"
							value="${usuarioAction.usuarioCorreo}" class="campo" maxlength="40"
							onkeyup="this.value = this.value.toUpperCase();"
							oninput="myMaxLength(this,40);"
							onblur="validarPatron(this, 'E');" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_usuarioCorreo') != null">
								<s:property value="getFieldErrors().get('err_usuarioCorreo')[0]" />
								<script>
									document.getElementById('_usuarioCorreo')
											.focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Perfil:</li>
						<li class="rformaTexto"><s:select name="usuarioAction.perfilId"
								id="_perfilId" cssClass="campo" list="listPerfil"
								listKey="perfilId" listValue="perfilNombre" headerKey=""
								headerValue="-- SELECCIONAR --" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_perfilId') != null">
								<s:property value="getFieldErrors().get('err_perfilId')[0]" />
								<script>
									document.getElementById('_perfilId')
											.focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Centro:</li>
						<li class="rformaTexto">
							<!--<s:select name="usuarioAction.centroId"
								id="_centroId" cssClass="campo" list="listCenter"
								listKey="centroId" listValue="centroNombre" headerKey=""
								headerValue="-- SELECCIONAR --" />-->
							<input type="text" id="_milista" class="campo" name="usuarioAction.centroNombre" 
								value="${usuarioAction.centroNombre}" list="_centros" placeholder="-- SELECCIONA --">
							<datalist id="_centros">
								<s:iterator id="lcen" value="#attr.listCenter" status="i">
									<option value="<s:text name="#lcen.centroNombre"/>">
								</s:iterator>
							</datalist>
						</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_centroId') != null">
								<s:property value="getFieldErrors().get('err_centroId')[0]" />
								<script>
									document.getElementById('_centroId')
											.focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro">3PL:</li>
						<li class="rformaTexto"><s:select name="usuarioAction._3PLId"
								id="_3PLID" cssClass="campo" list="list_3pl" listKey="_3PLID"
								listValue="_3PLNombre" headerKey=""
								headerValue="-- SELECCIONAR --" /></li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_3PLID') != null">
								<s:property value="getFieldErrors().get('err_3PLID')[0]" />
								<script>
									document.getElementById('_3PLID').focus();
								</script>
							</s:if></li>
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">*</span>Estado:</li>
						<li class="rformaTexto"><s:select
								name="usuarioAction.usuarioEstatus" id="_usuarioEstatus"
								cssClass="campo" list="listEstatus" listKey="value"
								listValue="value" headerKey="" headerValue="-- SELECCIONAR --" />
						</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_usuarioEstatus') != null">
								<s:property
									value="getFieldErrors().get('err_usuarioEstatus')[0]" />
								<script>
									document.getElementById('_usuarioEstatus')
											.focus();
								</script>
							</s:if></li>
					</ul>

					
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo">
						
						</span>Fecha nacimiento:</li>
						<li class="rformaTexto">
						<s:if test="usuarioAction.fechaNac == 0">
							<input type="text" id="_fechaNac"
							name="usuarioAction.fechaNac" class="campo"
							placeholder="YYYYMMDD" maxlength="8"
							onkeypress="return onlyNumbers(event);"
							onkeyup="numberMobile(event);" oninput="myMaxLength(this,8);" />
							<li class="lt13rojo">
						<s:if test="getFieldErrors().get('err_fechaNac') != null">
								<s:property value="getFieldErrors().get('err_fechaNac')[0]" />
								<script>
									document.getElementById('_fechaNac')
											.focus();
								</script>
							</s:if></li>					
							
						
						</s:if>
						<s:else>
						<input type="text" id="_fechaNac"
							name="usuarioAction.fechaNac" class="campo" value="${usuarioAction.fechaNac}"
							placeholder="YYYYMMDD" maxlength="8"
							onkeypress="return onlyNumbers(event);"
							onkeyup="numberMobile(event);" oninput="myMaxLength(this,8);" />
							<li class="lt13rojo">
						<s:if test="getFieldErrors().get('err_fechaNac') != null">
								<s:property value="getFieldErrors().get('err_fechaNac')[0]" />
								<script>
									document.getElementById('_fechaNac')
											.focus();
								</script>
							</s:if></li>
						
						</s:else>
						</li>
						
					</ul>
					<ul class="renglonForma">
						<li class="lt14ngro"><span class="lt13rojo"></span>Fecha
							ingreso:</li>
						<li class="rformaTexto">
						<s:if test="usuarioAction.fechaIngreso == 0">						
							<input type="text" id="_fechaIngreso"
							name="usuarioAction.fechaIngreso" 
							class="campo" placeholder="YYYYMMDD" maxlength="8"
							onkeypress="return onlyNumbers(event);"
							onkeyup="numberMobile(event);" oninput="myMaxLength(this,8);" />						
						</s:if>
						<s:else>						
							<input type="text" id="_fechaIngreso"
							name="usuarioAction.fechaIngreso" value="${usuarioAction.fechaIngreso}"
							class="campo" placeholder="YYYYMMDD" maxlength="8"
							onkeypress="return onlyNumbers(event);"
							onkeyup="numberMobile(event);" oninput="myMaxLength(this,8);" />
						</s:else>
						</li>
						<li class="lt13rojo"><s:if
								test="getFieldErrors().get('err_fechaIngreso') != null">
								<s:property value="getFieldErrors().get('err_fechaIngreso')[0]" />
								<script>
									document.getElementById('_fechaIngreso')
											.focus();
								</script>
							</s:if></li>
					</ul>
					<br>
				</div>
				<br>
			</div>
			
			<br>
			<div class="secBotones">
				<s:if test="bt_mostrar == true">
                    <button class="botonRosaM" id="bt_Event" type="button"	onclick="operacion('E');">Eventos</button>
					<s:if test="privAll == true || privUpdate == true">
						<button class="botonRosaM" id="bt_Update" type="button"	onclick="operacion('U');">Actualizar</button>
						<button class="botonGris03DescargaM" type="button" id="bt_Update" 	onclick="operacion('R');">Reiniciar Contrase&ntilde;a</button>
					</s:if>
					<s:if test="privAll == true || privDelete == true">
						<button class="botonGris03DescargaM" id="bEliminar_all"	type="button" onClick="operacion('D');">Bloquear</button>
					</s:if>					
				</s:if>
				<s:else>
					<s:if test="privAll == true || privCreate == true">
						<input type="button" class="botonRosaM" id="bt_Guardar" onClick="operacion('G');"  value="Guardar"/>
					</s:if>
				</s:else>
			</div>
			
			
			<br><br><br>
			<!-- Solo muestra seccion de vehiculos para cuando se va a actualizar y para usuarios repartidores -->
			<s:if test="#attr.usuarioAction.perfilId.equals(\"06\") || #attr.usuarioAction.perfilId.equals(\"09\")">
			<s:if test="bt_mostrar == true">
				<div class="area2">
					<div class="botonGris02">Veh&iacute;culos</div>
					<div class="obliga">
						<span>* Datos obligatorios</span>
					</div>
	
					<div class="fondoForm">
						<br />
						<style>
							@media screen and (max-device-width: 767px) {
								td:nth-of-type(1):before { content: "Placas"; }
								td:nth-of-type(2):before { content: "Descripcion"; }
								td:nth-of-type(3):before { content: "Tipo Servicio"; }
								td:nth-of-type(3):before { content: "Usuario Modifica"; }
								td:nth-of-type(4):before { content: "Fecha Modifica"; }
								td:nth-of-type(5):before { content: "Seleccionar"; }
								td:nth-of-type(6):before { content: "Editar"; }
								td:nth-of-type(7):before { content: "Eliminar"; }
							}
						</style>
						<div id="secTabla" class="capaTablaResp">
			    			<table id="genericTable" role="table" class="tablaResp">
								<thead role="rowgroup">
									<tr role="row" class="leyendaPagsD">
										<th role="columnheader">Placas</th>
										<th role="columnheader">Descripci&oacute;n</th>
										<th role="columnheader">Tipo Servicio</th>
										<th role="columnheader">Usuario Modifica</th>
										<th role="columnheader">Fecha Modifica</th>
										<th role="columnheader">Seleccionar</th>
										<th role="columnheader">Editar</th>
										<th role="columnheader">Eliminar</th>
									</tr>
								</thead>
								<tbody role="rowgroup">
									<s:iterator id="row" value="#attr.usuarioAction.lstvehiculo" status="i">
										<tr role="row" class="renglonRegistro">
											<td role="cell" class="renglonCelda"><s:text name="#row.placas"/></td>
											<td role="cell" class="renglonCelda"><s:text name="#row.descripcion"/></td>
											<td role="cell" class="renglonCelda"><s:text name="#row.tipoServicioNombre"/></td>
											<td role="cell" class="renglonCelda"><s:text name="#row.idCreacion"/></td>
											<td role="cell" class="renglonCelda"><s:text name="#row.fecCreacion"/></td>
											<td role="cell" class="renglonCelda" style="text-align: center">
												<s:if test="#row.seleccionada.equals(\"1\") == true">
													Veh&iacute;culo actualmente seleccionado
												</s:if>
												<s:else>
													<input type="button" class="botonRosaM" id="bt_sel" onClick="seleccionar('${row.placas}','${row.descripcion}');"  value="Seleccionar"/>
												</s:else>
											</td>
											<td role="cell" class="renglonCelda"><input type="button" class="botonRosaM" id="bt_sel" onClick="llenaDatos('${row.placas}','${row.descripcion}');"  value="Editar"/></td>
											<td role="cell" class="renglonCelda">
												<s:if test="privAll == true || privDelete == true">
													<input type="button" class="botonGris03DescargaM" id="bt_del" onClick="eliminaVehiculo('${row.placas}','${row.descripcion}');"  value="Eliminar"/>
												</s:if>
											</td>
										</tr>
									</s:iterator>
								</tbody>
							</table>
						</div>
						
						<br />
						<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Placas:</li>
							<li class="rformaTexto">
								<input type="text" id="_placas" name="placas" value="${placas}" class="campo" maxlength="10"
								onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,10);"
								onkeypress="return onlyAlfaNumerics(event);" />
							</li>
							<li class="lt13rojo">
								<s:if test="getFieldErrors().get('err_placas') != null">
									<s:property value="getFieldErrors().get('err_placas')[0]" />
									<script>
										document.getElementById('_placas').focus();
									</script>
								</s:if>
							</li>
						</ul>
						<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Descripci&oacute;n:</li>
							<li class="rformaTexto">
								<input type="text" id="_descripcion" name="descripcion" value="${descripcion}" class="campo" maxlength="99"
								onkeyup="alfaNumsMobile(event); this.value = this.value.toUpperCase();" oninput="myMaxLength(this,99);"
								onkeypress="return onlyAlfaNumerics(event);" />
							</li>
							<li class="lt13rojo">
								<s:if test="getFieldErrors().get('err_descripcion') != null">
									<s:property value="getFieldErrors().get('err_descripcion')[0]" />
									<script>
										document.getElementById('_descripcion').focus();
									</script>
								</s:if>
							</li>
						</ul>
						<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Tipo Servicio:</li>
							<li class="rformaTexto">
								<s:select
									name="tipoServicio" id="_tipoServicio" cssClass="campo" list="listTipoServicio" listKey="tipoServicioId" 
									listValue="tipoServicioNombre" headerKey="0" headerValue="-- SELECCIONAR --" />
							</li>
						</ul>
						<br>
					</div>
					<br>
				</div>
				<br>
				<div class="secBotones">
					<s:if test="privAll == true || privCreate == true || privUpdate == true">
						<input type="button" class="botonRosaM" id="bt_Guardar" onClick="operacion('VG');"  value="Guardar"/>
					</s:if>
				</div>
			</s:if>
			</s:if>
		</s:form>
	</div>
</body>
</html>