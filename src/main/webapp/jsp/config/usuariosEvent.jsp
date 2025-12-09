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

    <script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>
    <script type="text/javascript">
        $(window).load(function() {
            $(".loader").fadeOut("slow");
        });
    </script>

    <script type="text/javascript">
        function operacion(op) {
            if (op == 'B') {
                $(".loader").fadeIn();
                document.getElementById('form_usuario').action = "usuario-initUsuarios.action";
                document.getElementById('form_usuario').submit();
                $(".loader").fadeOut("slow");
            }
        }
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
<%@include file="/jsp/menu.jsp"%>

<!--section id="content" -->
<div class="area">

    <!-- titulo desktop -->
    <div class="lt11grisD">
        <ul class="tituloDesktop">
            <li>Configurar</li>
            <li>&nbsp;&gt;&nbsp;</li>
            <li class="tituloDesktopRosa">Usuarios > Eventos</li>
        </ul>
    </div>
    <div class="botonGris02M">Modificaciones de Usuario</div>

    <!-- notificaciones -->
    <s:if test="getFieldErrors().get('errors') != null">
        <div class="cuadroRojo" id="mi_msj_err">
            <p><s:text name="getFieldErrors().get('errors')"></s:text></p>
            <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');">
        </div>
    </s:if>

    <s:form id="form_usuario" namespace="/Config" onsubmit="showLoader();" method="post">
        <div class="area2">
            <div class="botonGris02">Modificaciones a Usuario ${usuarioAction.usuarioId} : ${usuarioAction.usuarioNombre}</div>
            <div class="obliga">
                <span></span>
            </div>

            <div class="fondoForm">
                <br />
                <div id="secTabla" class="capaTablaResp">
                    <table id="genericTable" role="table" class="tablaResp">
                        <thead role="rowgroup">
                        <tr role="row" class="leyendaPagsD">
                            <!--<th role="columnheader">Usuario</th>-->
                            <!--<th role="columnheader">Nombre</th>-->
                            <th role="columnheader">Tipo de Evento</th>
                            <th role="columnheader">Fecha Evento</th>
                            <th role="columnheader">Hora Evento</th>
                            <th role="columnheader">Usuario Evento</th>
                            <th role="columnheader">Nombre Usuaurio Evento</th>
                        </tr>
                        </thead>
                        <tbody role="rowgroup">
                        <s:iterator value="listaModificaciones">
                            <tr role="row" class="renglonRegistro">
                                <!--td role="cell" class="renglonCelda" style="vertical-align:text-top;">s:property value="usuario" -->
                                <!--td role="cell" class="renglonCelda" style="vertical-align:text-top;">s:property value="nombre" -->
                                <td role="cell" class="renglonCelda"><s:property value="tipoEvento" escape="false" /></td>
                                <td role="cell" class="renglonCelda" style="vertical-align:text-top;"><s:property value="fechaEvento" /></td>
                                <td role="cell" class="renglonCelda" style="vertical-align:text-top;"><s:property value="horaEvento" /></td>
                                <td role="cell" class="renglonCelda" style="vertical-align:text-top;"><s:property value="usuarioEvento" /></td>
                                <td role="cell" class="renglonCelda" style="vertical-align:text-top;"><s:property value="nombreUsuarioEvento" /></td>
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
            <button class="botonRosaM" id="bregresar" type="button" onclick="operacion('B');">
                <s:param name="usuarioAction.usuarioId" value="usuarioId" />
                <s:param name="usuarioAction.centroEmpresa" value="centroEmpresa" />
                <s:param name="usuarioAction.centroEmpName" value="centroEmpName" />
                <s:param name="usuarioAction._3PLId" value="_3PLId" />
                Regresar
            </button>
        </div>
    </s:form>
</div>
</body>
</html>