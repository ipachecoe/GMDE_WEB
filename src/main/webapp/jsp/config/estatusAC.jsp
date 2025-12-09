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
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/movil.css"	media="(max-device-width:767px)">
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
		$(document).ready(function() {
			$('#forma').on('keyup keypress', function(e) {
				var keyCode = e.keyCode || e.which;
				if (keyCode === 13) {	
					e.preventDefault();
					return false;
				}
			});
		});	

		function obtenerCentros3PL(){
			$(".loader").fadeIn();
			document.getElementById('form_estatus').action = "${pageContext.request.contextPath}/Config/estatus-initEstatus.action";
			document.getElementById('form_estatus').submit();
		}
		
		function operacion(op)
		{
			if(op == 'D')
			{
				$(".loader").fadeIn();
				document.getElementById('form_estatus').action="estatus-estatusDelet.action";
				document.getElementById('form_estatus').submit();
				$(".loader").fadeOut("slow");
			}
			
			if(op == 'U')
				{
					$(".loader").fadeIn();
					document.getElementById('form_estatus').action="estatus-estatusUpdate.action";
					document.getElementById('form_estatus').submit();
					$(".loader").fadeOut("slow");
				}
						
			
			if(op == 'R')
			{
				$(".loader").fadeIn();
				document.getElementById('form_estatus').action="estatus-initEstatus.action";
				document.getElementById('form_estatus').submit();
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
					<li>Configurar<li>
					<li>&nbsp;&gt;&nbsp;</li>
					<li class="tituloDesktopRosa">Estatus</li>
				</ul>
			</div>
		
			<div class="botonGris02M">Configuraci&oacute;n de Estatus</div>
		
			<!-- notificaciones -->
		<s:if test="getFieldErrors().get('OK') != null">
				<div class="cuadroVerde" id="mi_msj_ok">	<p><s:text name="getFieldErrors().get('OK')"> </s:text>
				</p>
			    <img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');">
			    </div>
			</s:if>
				
			<s:if test="getFieldErrors().get('errors') != null">
				<div class="cuadroRojo" id="mi_msj_err"> 
				<p><s:text name="getFieldErrors().get('errors')"></s:text></p>
				 <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');"></div>
			</s:if>
			
			
	<s:form  id="form_estatus"  name="estatus" action="estatus-estatusAdd" namespace="/Config"  onsubmit="showLoader();" method="post">			
			
			<div class="area2">
				<div class="botonGris02">Configuraci&oacute;n de Estatus</div>
				<div class="obliga"><span>* Datos obligatorios</span></div>
				
				<div class="fondoForm">
		    		<br>		    		
		    			<s:if test="bt_mostrar == true">
						<ul class="renglonForma">
						    <li class="lt14ngro"><span class="lt13rojo">*</span>Tipo de equivalencia:</li>
						    <li class="rformaTexto">
						        <input type="radio" id="_estatusCausalEstatus" name="estatus.estatusCausal" value="Estatus"
						               ${estatus.estatusCausal == 'Estatus' ? 'checked' : ''} />
						        <label class="lt14ngro" for="_estatusCausalEstatus">Estatus</label>
						
						        <input type="radio" id="_estatusCausalCausal" name="estatus.estatusCausal" value="Causal"
						               ${estatus.estatusCausal == 'Causal' ? 'checked' : ''} />
						        <label class="lt14ngro" for="_estatusCausalCausal">Causal</label>
						    </li>
						</ul>
						<ul class="renglonForma">
								<li class="lt14ngro"><span class="lt13rojo">*</span>3PL:</li>
							<li class="rformaTexto">
								<input type="text"  id="_3plid" name="estatus.nombre" readonly="readonly" class="campo"  value="${estatus.nombre}"
								maxlength="5" oninput="myMaxLength(this,5);"/>
								<input type="hidden" name="estatus._3plid" id="hdnId" value="${estatus._3plid}"/>
							</li>
							<li class="lt13rojo">
								<s:if test="getFieldErrors().get('err_3plid') != null">
								<s:property value="getFieldErrors().get('err_3plid')[0]"/>
								<script>document.getElementById('_3plid').focus();</script></s:if>
							</li>
						</ul>
						<ul class="renglonForma">
								<li class="lt14ngro"><span class="lt13rojo">*</span>Estatus 3PL:</li>
							<li class="rformaTexto">
								<input type="text" id="_estatusEnt3PL" name="estatus.estatusEnt3PL" readonly="readonly" value="${estatus.estatusEnt3PL}" 
								class="campo" maxlength="30" oninput="myMaxLength(this,30);" />
							</li>
							<li class="lt13rojo">
								<s:if test="getFieldErrors().get('err_estatusEnt3PL') != null">
								<s:property value="getFieldErrors().get('err_estatusEnt3PL')[0]"/>
								<script>document.getElementById('_estatusEnt3PL').focus();</script></s:if>
							</li>
						</ul>		    		
		    		</s:if>
		    		
		    		<s:else>
						<ul class="renglonForma">
						    <li class="lt14ngro"><span class="lt13rojo">*</span>Tipo de equivalencia:</li>
						    <li class="rformaTexto">
						        <input type="radio" id="_estatusCausalEstatus" name="estatus.estatusCausal" value="Estatus"
						               ${estatus.estatusCausal == 'Estatus' ? 'checked' : ''} />
						        <label class="lt14ngro" for="_estatusCausalEstatus">Estatus</label>
						
						        <input type="radio" id="_estatusCausalCausal" name="estatus.estatusCausal" value="Causal"
						               ${estatus.estatusCausal == 'Causal' ? 'checked' : ''} />
						        <label class="lt14ngro" for="_estatusCausalCausal">Causal</label>
						    </li>
						</ul>
						<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>3PL:</li>
						<li class="rformaTexto">	
							<s:select name="estatus._3plid" id="_3plid" class="campo"
								list="list_3PL" listKey="_3PLID" listValue="_3PLNombre"
								headerKey="" headerValue="-- SELECCIONAR --" />						
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_3plid') != null">
							<s:property value="getFieldErrors().get('err_3plid')[0]"/>
							<script>document.getElementById('_3plid').focus();</script></s:if>
						</li>
					</ul>
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Estatus 3PL:</li>
						<li class="rformaTexto">
							<input type="text" id="_estatusEnt3PL" name="estatus.estatusEnt3PL"  value="${estatus.estatusEnt3PL}" 
							class="campo" maxlength="30" oninput="myMaxLength(this,30);" />
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_estatusEnt3PL') != null">
							<s:property value="getFieldErrors().get('err_estatusEnt3PL')[0]"/>
							<script>document.getElementById('_estatusEnt3PL').focus();</script></s:if>
						</li>
					</ul>
		    		</s:else>
					
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Estatus 4PL:</li>
						<li class="rformaTexto">
							<input type="text" id ="_estatusEntLiv" name="estatus.estatusEntLiv" class="campo"  value="${estatus.estatusEntLiv}" 
							 maxlength="30" oninput="myMaxLength(this,30);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_estatusEntLiv') != null">
							<s:property value="getFieldErrors().get('err_estatusEntLiv')[0]"/>
							<script>document.getElementById('_estatusEntLiv').focus();</script></s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Estatus GMDE:</li>
						<li class="rformaTexto">
							<input type="text" id ="_estatusEntGmde" name="estatus.estatusEntGmde" class="campo"  value="${estatus.estatusEntGmde}" 
							 maxlength="30" oninput="myMaxLength(this,30);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_estatusEntOms') != null">
							<s:property value="getFieldErrors().get('err_estatusEntOms')[0]"/>
							<script>document.getElementById('_estatusEntOms').focus();</script></s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Estatus OMS:</li>
						<li class="rformaTexto">
							<input type="text" id ="_estatusEntOms" name="estatus.estatusEntOms" class="campo"  value="${estatus.estatusEntOms}" 
							 maxlength="30" oninput="myMaxLength(this,30);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_estatusEntOms') != null">
							<s:property value="getFieldErrors().get('err_estatusEntOms')[0]"/>
							<script>document.getElementById('_estatusEntOms').focus();</script></s:if>
						</li>
					</ul>
					
					<!-- 
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo"></span>Causal:</li>
						<li class="rformaTexto">
							<input type="text" id ="_EstatusCausal" name="estatus.estatusCausal" class="campo"  value="${estatus.estatusCausal}" 
							 maxlength="30" onkeyup="alfaNumsMobileBajo(event); this.value = this.value.toUpperCase();" 
							 oninput="myMaxLength(this,30);" onkeypress="return onlyAlfaNumericsBajo(event);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_EstatusCausal') != null">
							<s:property value="getFieldErrors().get('err_EstatusCausall')[0]"/>
							<script>document.getElementById('_EstatusCausal').focus();</script></s:if>
						</li>
					</ul>
					 -->
					 
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Tipo de Centro:</li>
						<li class="rformaTexto">
							<s:select name="estatus.tipoCentro" id="_listTipo" class="campo" list="listTipo" 
									listKey="id" listValue="value" headerKey="" headerValue="-- SELECCIONAR --"/>
						</li>
						
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_tipoCentro') != null">
							<s:property value="getFieldErrors().get('err_tipoCentro')[0]"/>
							<script>document.getElementById('_listTipo').focus();</script></s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo"></span>Cabecero Micrositio:</li>
						<li class="rformaTexto">
							<input type="text" id ="_estatusEntHeader" name="estatus.estatusEntHeader" class="campo"  value="${estatus.estatusEntHeader}" 
							 maxlength="30" oninput="myMaxLength(this,30);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_estatusEntHeader') != null">
							<s:property value="getFieldErrors().get('err_estatusEntHeader')[0]"/>
							<script>document.getElementById('_estatusEntHeader').focus();</script></s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo"></span>Cabecero Color:</li>
						<li class="rformaTexto">
							<s:select name="estatus.estatusEntColor" id="_color" class="campo" list="listColores" 
									 listKey="id" listValue="value" headerKey="Black" headerValue="Negro"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_estatusEntColor') != null">
							<s:property value="getFieldErrors().get('err_estatusEntColor')[0]"/>
							<script>document.getElementById('_estatusEntColor').focus();</script></s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo"></span>T&iacute;tulo Micrositio:</li>
						<li class="rformaTexto">
							<input type="text" id ="_estatusEntTitulo" name="estatus.estatusEntTitulo" class="campo"  value="${estatus.estatusEntTitulo}" 
							 maxlength="50" oninput="myMaxLength(this,50);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_estatusEntTitulo') != null">
							<s:property value="getFieldErrors().get('err_estatusEntTitulo')[0]"/>
							<script>document.getElementById('_estatusEntTitulo').focus();</script></s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo"></span>Descripci&oacute;n Micrositio:</li>
						<li class="rformaTexto">
							<input type="text" id ="_estatusEntDescripcion" name="estatus.estatusEntDescripcion" class="campo"  value="${estatus.estatusEntDescripcion}" 
							 maxlength="100" oninput="myMaxLength(this,100);"/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_estatusEntDescripcion') != null">
							<s:property value="getFieldErrors().get('err_estatusEntDescripcion')[0]"/>
							<script>document.getElementById('_estatusEntDescripcion').focus();</script></s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo"></span>Env&iacute;o a Micrositio:</li>
						<li class="rformaTexto">
							<s:if test="estatus.estatusEntEnvio.equals(\"1\")">
								<s:checkbox name="envio" id="_estatusEntEnvio" fieldValue="true" value="true"/>
							</s:if><s:else>
								<s:checkbox name="envio" id="_estatusEntEnvio" fieldValue="true"/>
							</s:else>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_estatusEntEnvio') != null">
							<s:property value="getFieldErrors().get('err_estatusEntEnvio')[0]"/>
							<script>document.getElementById('_estatusEntEnvio').focus();</script></s:if>
						</li>
					</ul>
					
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo"></span>Icono de Alerta Micrositio:</li>
						<li class="rformaTexto">
							<s:if test="estatus.estatusEntWarning.equals(\"1\")">
								<s:checkbox name="warning" id="_estatusEntWarning" fieldValue="true" value="true"/>
							</s:if><s:else>
								<s:checkbox name="warning" id="_estatusEntWarning" fieldValue="true"/>
							</s:else>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_estatusEntWarning') != null">
							<s:property value="getFieldErrors().get('err_estatusEntWarning')[0]"/>
							<script>document.getElementById('_estatusEntWarning').focus();</script></s:if>
						</li>
					</ul>
				<!--	<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo"></span>Push ATG:</li>
						<li class="rformaTexto">
							<s:if test="estatus.estatuPushATG.equals(\"1\")">
								<s:checkbox name="warning" id="_estatuPushATG" fieldValue="true" value="true"/>
							</s:if><s:else>
								<s:checkbox name="warning" id="_estatuPushATG" fieldValue="true"/>
							</s:else>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_estatuPushATG') != null">
							<s:property value="getFieldErrors().get('err_estatuPushATG')[0]"/>
							<script>document.getElementById('_estatuPushATG').focus();</script></s:if>
						</li>
					</ul>   -->
					
					<s:if test="isAdmin()">
					<ul class="renglonForma">
						<li class="lt14ngro">Empresa:</li>
						<li class="rformaTexto">
							<s:select name="empresa" id="empresaID" cssClass="campo" headerValue="-- SELECCIONA --"
								list="#session.SESION_EMPRESAS" listKey="empresaId" listValue="empresaNom"
								headerKey=""/>
						</li>
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_empresaID') != null">
								<s:property value="getFieldErrors().get('err_empresaID')[0]"/>
								<script>document.getElementById('empresaID').focus();</script>
							</s:if>
						</li>
					</ul>
					</s:if>
					<!--  
					<ul class="renglonForma">
							<li class="lt14ngro"><span class="lt13rojo">*</span>Notifica Estatus:</li>
						<li class="rformaTexto">
							<s:select name="estatus.EstatusNotificaSistem" id="_EstatusNotificaSis" class="campo" list="listEstatusNotificaSis" 
									listKey="id" listValue="value" headerKey="" headerValue="-- SELECCIONAR --"/>
						</li>
						
						<li class="lt13rojo">
							<s:if test="getFieldErrors().get('err_EstatusNotificaSis') != null">
							<s:property value="getFieldErrors().get('err_EstatusNotificaSis')[0]"/>
							<script>document.getElementById('_EstatusNotificaSis').focus();</script></s:if>
						</li>
					</ul> -->
		    
		    		<br>
				</div>
				<br>					
			</div>
			
			<br>
			
			<div class="secBotones">
				<button class="botonGris03RegresaM" id="bRegresar" type="button" onClick="operacion('R');">Regresar</button>
				<s:if test="privAll == true">
				
				
					<s:if test="bt_mostrar == true">
					<button  class="botonRosaM" id="bt_Update"  type="button" onclick="operacion('U');">Actualizar</button>	
					<button class="botonGris03DescargaM" id="bEliminar" type="button" onClick="operacion('D');">Eliminar</button>
						
					</s:if><s:else>
					<button  class="botonRosaM" id="bt_Guardar"  onclick="estatusAdd();">Guardar</button>	
					</s:else>		
															
			
			</s:if> <s:elseif test="privCreate == true">
					<s:if test="bt_mostrar == true">
					
					</s:if><s:else>
							<button  class="botonRosaM" id="bt_Guardar"  onclick="estatusAdd();">Guardar</button>				
					
					</s:else>
						
			
			</s:elseif><s:elseif test="privDelete == true">
					<button class="botonGris03DescargaM" id="bEliminar" type="button" onClick="operacion('D');">Eliminar</button>	
			
			</s:elseif> <s:elseif test="privReed == true">
			</s:elseif><s:elseif test="privUpdate == true">
					<button  class="botonRosaM" id="bt_Update" type="button" onclick="operacion('U');">Actualizar</button>			
			</s:elseif>		
							
			</div>
			
			
			</s:form>	
	</div>
	
	


</body>
</html>