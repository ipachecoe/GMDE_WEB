<%@page import="com.liverpool.fourpl.beans.Usuario"%>
<%@page import="java.util.Optional"%>
<%@ page import="java.util.Map.Entry"%>
<%@ page import="java.util.List" %>
<%@ page import="com.liverpool.fourpl.helpers.json.service.JsonHelper" %>
<%@ page import="com.liverpool.fourpl.beans.Funciones" %>
<%@taglib  uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<%
Usuario usuario = (Usuario)request.getSession().getAttribute("SESION_USUARIO");
Boolean isUserMaster = usuario.getIsMaster();
pageContext.setAttribute("isUserMaster", isUserMaster);
%>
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
  
    <script type="text/javascript" src="${pageContext.request.contextPath}/jsp/config/js/privilegios.js"></script>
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
    </script>
</head>
<body>
    <div class="loader"></div>     
    <%@include file="/jsp/menu.jsp"%>
    <s:form name="config" id="config" action="config-savePrivilegios" namespace="/Config" method="post" onsubmit="showLoader();return loadCheckboxValue();" >
        <s:hidden name="jsonPrivilegiosModificados" id="_jsonPrivilegiosModificados"></s:hidden>
        <div class="area">
            <!-- titulo desktop -->
            <div class="lt11grisD">
                <ul class="tituloDesktop">
                    <li>Configurar<li>
                    <li>&nbsp;&gt;&nbsp;</li>
                    <li class="tituloDesktopRosa">Privilegios</li>
                </ul>
            </div>
        
            <div class="botonGris02M">Configuraci&oacute;n de Privilegios</div>
            <!-- notificaciones -->
            <s:if test="getFieldErrors().get('msg_success') != null">
                <div class="cuadroVerde" id="mi_msj_ok"> <p><s:text name="getFieldErrors().get('msg_success')"></s:text></p> <img src="../img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');"></div>
            </s:if>
            <s:if test="getFieldErrors().get('msg_error') != null">
                <div class="cuadroRojo" id="mi_msj_err"> <p><s:text name="getFieldErrors().get('msg_error')"></s:text></p> <img src="../img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');"></div>
            </s:if>
            <s:if test="getFieldErrors().get('msg_warning') != null">
                <div class="cuadroAmarillo" id="mi_msj_war"> <p><s:text name="getFieldErrors().get('msg_warning')"></s:text></p><img src="../img/liv-close-amaM.png" onclick="cerrar('mi_msj_war');"></div>
            </s:if>
            
            <div class="area2">
                <div class="botonGris02">Configuraci&oacute;n de Privilegios</div>
                <div class="obliga"><span>* Datos obligatorios</span></div>
                
                <div class="fondoForm">
                    <br>
                    
                    <ul class="renglonForma">
                        <li class="lt14ngro"><span class="lt13rojo">*</span>Perfil:</li>
                        <li class="rformaTexto">
                            <s:select name="strPerfilId" id="_perfilId" cssClass="campo" list="#attr.SESION_LISTA_PERFIL" 
                                        listKey="perfilId" listValue="perfilNombre" headerKey="" headerValue="-- SELECCIONAR --" onchange="selectPrivilegio()"/>
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_perfilId') != null"><s:property value="getFieldErrors().get('err_perfilId')[0]"/><script>document.getElementById('_perfilId').focus();</script></s:if>
                        </li>
                    </ul>
                    <ul class="renglonForma">
                            <li class="lt14ngro">Seleccionar Todo:</li>
                        <li class="rformaTexto">
                            <input type="checkbox" name="all" id="_all" onchange="uploadAll()" ${strPerfilId == null || strPerfilId.isEmpty() ? 'disabled="disabled"' : '' } />
                        </li>
                        <li class="lt13rojo">
                            <s:if test="getFieldErrors().get('err_usoCFDI') != null"><s:property value="getFieldErrors().get('err_usoCFDI')[0]"/><script>document.getElementById('_usoCFDI').focus();</script></s:if>
                        </li>
                    </ul>
                    <s:if test="#attr.SESION_USUARIO.isMaster">
                        <ul class="renglonForma">
                            <li class="lt14ngro">Perfil Master:</li>
                            <li class="rformaTexto">
                                <s:checkbox name="isPerfilMaster" disabled="strPerfilId == null || strPerfilId == #attr.SESION_USUARIO.perfilId"></s:checkbox>
                            </li>
                        </ul>
                    </s:if>
                    <c:if test="${strPerfilId != null && !strPerfilId.isEmpty()}">
                        <s:iterator value="funciones" var="funcion" status="rowStatus">
                            <%
                            List<?> modulo = (List<?>)((Entry<?,?>)pageContext.findAttribute("funcion")).getValue();
                            Optional<?> hm = modulo.stream().filter(m -> "HIDE-MODULE".equals(((Funciones)m).getFuncionOper())).findFirst();
                            if(isUserMaster || !hm.isPresent() || !((Funciones)hm.get()).getOnOff()){
                            %>
                                <br/>
                                <div class="fondoTitulo">
                                    ${funcion.key}
                                </div>
                                <br/>
                                <ul class="renglonForma">
                                    <c:forEach var="modulo" items="${funcion.value}">
                                        <c:if test="${modulo.funcionOper!='HIDE-MODULE'}">
                                            <li class="lt14ngro">${modulo.funcionOperDesc}:</li>
                                            <li class="rformaTexto">
                                                <input type="checkbox" 
                                                    id='${modulo.funcionModulo}-_-${modulo.funcionOper}-_-${modulo.funcionModuloDesc}' 
                                                    name='${modulo.funcionModuloDesc}' 
                                                    class="ckbPriv"
                                                    onclick="ckbPrivilegioClick('${modulo.funcionModulo}', '${modulo.funcionModuloDesc}', '${modulo.funcionOper}', this)"
                                                    ${modulo.onOff ? 'checked' : ''}/>
                                            </li>
                                        </c:if>
                                        <c:if test="${modulo.funcionOper=='HIDE-MODULE' && isUserMaster}">
                                            <div class="privOcultarModulo">
                                                <div class="lt14ngro">${modulo.funcionOperDesc}:</div>
                                                <div class="rformaTexto">
                                                    <input type="checkbox" 
                                                        id='${modulo.funcionModulo}-_-${modulo.funcionOper}-_-${modulo.funcionModuloDesc}' 
                                                        name='${modulo.funcionModuloDesc}' 
                                                        class="ckbPriv"
                                                        onclick="ckbPrivilegioClick('${modulo.funcionModulo}', '${modulo.funcionModuloDesc}', '${modulo.funcionOper}', this)"
                                                        ${modulo.onOff ? 'checked' : ''}/>
                                                </div>
                                            </div>
                                        </c:if>
                                    </c:forEach>
                                </ul>
                            <% } %>
                        </s:iterator>
                    </c:if>
                    <br>
                </div>
                <br>
            </div>
            
            <br>
            
            <div class="secBotones">
                <button class="botonRosaM" id="benviar"  onclick="savePrivilegios();">Guardar</button>
            </div>
        </div>
        <input hidden="true" id="originalPriv" value='${JsonHelper.toJson(funciones)}'/>
    </s:form>
</body>
</html>