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

        <script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>
        <script type="text/javascript">
            $(window).load(function() {
                $(".loader").fadeOut("slow");
            });
        </script>
        <script type="text/javascript">
            function operacion(op) {
                if (op == 'N') {
                    $(".loader").fadeIn();
                    document.getElementById('form_usuario').action = "usuario-nuevoUser.action";
                    document.getElementById('form_usuario').submit();
                    $(".loader").fadeOut("slow");
                }
            }
            function FunctionFiltroCombo(sel, idinput) {
                var input, filter, table, tr, td, i, txtValue;
                input = document.getElementById(idinput);
                filter = input.value.toUpperCase();
                table = document.getElementById("genericTable");
                tr = table.getElementsByTagName("tr");
                for (i = 0; i < tr.length; i++) {
                    td = tr[i].getElementsByTagName("td")[sel];
                    if (td) {
                        txtValue = td.textContent || td.innerText;
                        if (txtValue.toUpperCase() == filter || '' == filter) {
                            tr[i].style.display = "";
                        } else {
                            tr[i].style.display = "none";
                        }
                    }
                }
            }
            function hideLoader(){
                console.log("EntraHidden");
                $(".loader").fadeOut("slow");
            }
            function descargarReporte() {
                document.getElementById('form_usuario').action = 'usuario-descargarReporte.action';
                document.getElementById('form_usuario').submit();
            }
            $(document).ready(function() {
                $('#form_usuario').submit(function() {
                    $.ajax({
                      type: 'POST',
                      complete: function (jqXHR, textStatus) {
                          console.log("finaliza");
                          hideLoader();
                      }
                    });
                });
            });
        </script>
        <style>
            @media screen and (max-device-width: 767px) {
                td:nth-of-type(1):before { content: "Usuario"; }
                td:nth-of-type(2):before { content: "Empresa"; }
                td:nth-of-type(3):before { content: "Perfil"; }
                td:nth-of-type(4):before { content: "Centro"; }
                td:nth-of-type(5):before { content: "Nombre"; }
                td:nth-of-type(6):before { content: "Correo"; }
                td:nth-of-type(7):before { content: "Estado"; }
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
                    <li class="tituloDesktopRosa">Usuarios</li>
                </ul>
            </div>
            <div class="botonGris02M">Configuraci&oacute;n de Usuarios</div>
            <!-- notificaciones -->
            <s:if test="getFieldErrors().get('errors') != null">
                <div class="cuadroRojo" id="mi_msj_err">
                    <p><s:text name="getFieldErrors().get('errors')"></s:text></p>
                    <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');">
                </div>
            </s:if>
            <s:form id="form_usuario" action="usuario-UsuariosAcGetAll" namespace="/Config" onsubmit="showLoader();" method="post">
                <button class="botonGrisDescargaUsuarios" type="button" onclick="descargarReporte();" id="btnDescargarUsuarios">Descargar</button>
                <div class="area2" style="display: inline-block;">
                    <div class="botonGris02">Configuraci&oacute;n de Usuarios</div>
                    <div class="obliga"><span>* Datos obligatorios</span></div>
                    <div class="fondoForm">
                        <br/><br/>
                        <div id="secTabla" class="capaTablaResp">
                            <table id="genericTable" role="table" class="tablaResp">
                                <thead role="rowgroup">
                                <tr role="row" class="leyendaPagsD">
                                    <th role="columnheader">Usuario</th>
                                    <th role="columnheader">Empresa</th>
                                    <th role="columnheader">Perfil</th>
                                    <th role="columnheader">Centro</th>
                                    <th role="columnheader">Nombre</th>
                                    <th role="columnheader">Correo</th>
                                    <th role="columnheader">Estado</th>
                                </tr>
                                <tr role="row" class="leyendaPagsD">
                                    <th role="columnheader">
                                        <input type="text" id="usuario_fintro" class="campoFiltro" maxlength="20"
                                               onkeyup="FunctionFiltro(0, this.id)" oninput="myMaxLength(this,20);"
                                               onkeypress="return onlyAlfaNumerics(event);"/>
                                    </th>
                                    <th role="columnheader">
                                        <input type="text" id="empresa_filtro" class="campoFiltro" maxlength="40"
                                               onkeyup="FunctionFiltro(1, this.id)" oninput="myMaxLength(this,40);"
                                               onkeypress="return onlyAlfaNumerics(event);"/>
                                    </th>
                                    <th role="columnheader">
                                        <input type="text" id="perfil_filtro" class="campoFiltro" maxlength="40"
                                               onkeyup="FunctionFiltro(2, this.id)" oninput="myMaxLength(this,40);"
                                               onkeypress="return onlyAlfaNumerics(event);"/>
                                    </th>
                                    <th role="columnheader">
                                        <input type="text" id="centro_filtro" class="campoFiltro" maxlength="40"
                                               onkeyup="FunctionFiltro(3, this.id)" oninput="myMaxLength(this,40);"
                                               onkeypress="return onlyAlfaNumerics(event);"/>
                                    </th>
                                    <th role="columnheader">
                                        <input type="text" id="nombre_filtro" class="campoFiltro" maxlength="40"
                                               onkeyup="FunctionFiltro(4, this.id)" oninput="myMaxLength(this,40);"
                                               onkeypress="return onlyAlfaNumerics(event);"/>
                                    </th>
                                    <th role="columnheader">
                                        <input type="text" id="correo_filtro" class="campoFiltro" maxlength="40"
                                               onkeyup="FunctionFiltro(5, this.id)" size="20" oninput="myMaxLength(this,40);"
                                               onkeypress="return onlyAlfaNumerics(event);"/>
                                    </th>
                                    <th role="columnheader">
                                        <s:select name="estatus" id="estado_filtro" cssClass="campo" list="listStatus"
                                                  listKey="descripcion" listValue="nombre" headerKey=""
                                                  onchange="FunctionFiltroCombo(6, this.id)"/>
                                    </th>
                                </tr>
                                </thead>
                                <tbody role="rowgroup">
                                <s:iterator value="listUserGetAll">
                                    <tr role="row" class="renglonRegistro">
                                        <td role="cell" class="renglonCelda">
                                            <s:if test="usuarioEstatus != 'Bloqueado'">
                                                <s:a id="_usuarioInit" class="lt13rosa" action="usuario-usuarioGet.action">
                                                    <s:property value="usuarioId"/>
                                                    <s:param name="usuarioAction.usuarioId" value="usuarioId"/>
                                                    <s:param name="usuarioAction.centroEmpresa" value="centroEmpresa"/>
                                                    <s:param name="usuarioAction.centroEmpName" value="centroEmpName"/>
                                                    <s:param name="usuarioAction._3PLId" value="_3PLId"/>
                                                </s:a>
                                            </s:if>
                                            <s:else>
                                                <div class="lt13rosa">
                                                    <s:property value="usuarioId"/>
                                                </div>
                                            </s:else>
                                        </td>
                                        <td role="cell" class="renglonCelda"><s:property value="centroEmpDesc"/></td>
                                        <td role="cell" class="renglonCelda"><s:property value="perfilDesc"/></td>
                                        <td role="cell" class="renglonCelda"><s:property value="centroDesc"/></td>
                                        <td role="cell" class="renglonCelda"><s:property value="usuarioNombre"/></td>
                                        <td role="cell" class="renglonCelda"><s:property value="usuarioCorreo"/></td>
                                        <td role="cell" class="renglonCelda"><s:property value="usuarioEstatus"/></td>
                                    </tr>
                                </s:iterator>
                                </tbody>
                            </table>
                        </div>
                        <br/>
                        <br/>
                    </div>
                    <br>
                </div>
                <br>
                <div class="secBotones">
                    <!--button class="botonGris03RegresaM" id="cancelar" type="button" onclick="atras('algo');">Cancelar</button-->
                    <s:if test="privAll == true">
                        <button class="botonRosaM" id="benviar" type="button" onclick="operacion('N');">Nuevo</button>
                    </s:if>
                    <s:elseif test="privCreate == true">
                        <button class="botonRosaM" id="benviar" type="button" onclick=" operacion('N');">Nuevo</button>
                    </s:elseif>
                </div>
            </s:form>
        </div>
    </body>
</html>