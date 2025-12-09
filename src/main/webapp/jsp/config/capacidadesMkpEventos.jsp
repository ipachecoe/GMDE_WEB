<%@ taglib prefix="s" uri="/struts-tags"%>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<meta http-equiv="Expires" content="never">
<meta http-equiv="CACHE-CONTROL" content="Private">
<meta name="viewport" content="width=device-width, initial-scale=1.0,user-scalable=no">
<title>4PL Liverpool</title>
<!-- Cargamos Jquery desde su directorio CDN -->
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/basicos.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/movil.css" media="(max-device-width:767px)">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/desktop.css" media="(min-device-width:768px)">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/fonts.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/jquery-ui.min.css">

<script type="text/javascript" src="${pageContext.request.contextPath}/js/util.js"></script>
<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>
<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-ui.min.js"></script>

<script type="text/javascript">
    var page = 0;
    var filterTimeOut;
    document.addEventListener("DOMContentLoaded", function(){
        var inputFilterK = document.getElementById("filterKey");
        var inputFilterV = document.getElementById("filterValue");
        
        var keys = inputFilterK.value.split(",");
        var values = inputFilterV.value.split(",")
        
        for(var i=0; i<keys.length && inputFilterK.value; i++){
            document.getElementById(keys[i]).value = values[i];
        }
        
        var inputPage = document.getElementById("page");
        
        if(!inputPage.value){
            inputPage.value = 0;
        }
        page = inputPage.value;
        document.getElementById("navPage").innerHTML = inputPage.value
    });
    $(window).load(function() {
        $(".loader").fadeOut("slow");
    });

    function nextPage(){
        var rows = document.getElementsByClassName("renglonRegistro");
        if(!rows || rows.length <= 0){
            return;
        }
        $(".loader").fadeIn();
        page++;
        FunctionAuditFiltro(false);
    }
    function beforePage(){
        if(page <= 0){  
            page = 0;
            return;
        }
        page--;
        $(".loader").fadeIn();
        FunctionAuditFiltro(false);
    }
    
    function FunctionAuditFiltro(resetPage) {
        
        clearTimeout(filterTimeOut);
        var inputsFilter = document.getElementById("rowFilters").getElementsByTagName("input");
        var input;
        var strFilterValues = "";
        var strFilterKeys = "";
        if(resetPage){
            page = 0;
        }
        
        for (i = 0; i < inputsFilter.length; i++) {
            
            input = inputsFilter[i];
        
            if(input.value){
                if(strFilterKeys){
                    strFilterKeys += ",";
                    strFilterValues += ",";
                }
                
                strFilterValues += input.value;
                strFilterKeys += input.id;
            }
        }
        var inputFilterV = document.getElementById("filterValue");
        inputFilterV.value = strFilterValues;
        var inputFilterK = document.getElementById("filterKey");
        inputFilterK.value = strFilterKeys;
        var inputPage = document.getElementById("page");
        inputPage.value = page;
        var rows = document.getElementsByClassName("renglonRegistro");
        filterTimeOut = setTimeout(function(){
            $(".loader").fadeIn();
            document.getElementById('auditFilterForm').submit();
        },1000);
        
    }
    function searchByDate() {
        $(".loader").fadeIn();
        document.getElementById('searchByDateForm').submit();
    }
    jQuery(document).ready(function(){
        $( "#_fecini" ).datepicker({ changeMonth:true, changeYear:true, dateFormat: "dd/mm/yy" });
        $( "#_fecfin" ).datepicker({ changeMonth:true, changeYear:true, dateFormat: "dd/mm/yy" });
    });
</script>

    <style>
    
        @media screen and (max-device-width: 767px) {
        
            td:nth-of-type(1):before { content: "Proveedor"; }
            td:nth-of-type(2):before { content: "Hub"; }
            td:nth-of-type(3):before { content: "Evento"; }
            td:nth-of-type(4):before { content: "Cantidad"; }
            td:nth-of-type(5):before { content: "Fecha Evento"; }
            td:nth-of-type(6):before { content: "Usuario"; }
            td:nth-of-type(7):before { content: "Nombre Usuario"; }
            td:nth-of-type(8):before { content: "Fecha Modificado"; }
        }
    
    </style>

</head>
<body>
    <div class="loader"></div>
    <%@include file="/jsp/menu.jsp"%>

    <div class="areaAudit">

        <!-- titulo desktop -->
        <div class="lt11grisD">
            <ul class="tituloDesktop">
                <li>Configurar
                <li>
                <li>&nbsp;&gt;&nbsp;</li>
                <li class="tituloDesktopRosa">Capacidades Flash MKP</li>
                <li>
                <li>&nbsp;&gt;&nbsp;</li>
                <li class="tituloDesktopRosa">Eventos</li>
            </ul>
        </div>

        <!-- notificaciones -->
        <s:if test="getFieldErrors().get('OK') != null">
            <div class="cuadroVerde" id="mi_msj_ok" style="margin: 0px auto 10px auto; display: block; width: 92.5%;">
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
            <div class="cuadroRojo" id="mi_msj_err" style="margin: 0px auto 10px auto; display: block; width: 92.5%;">
                <p>
                    <s:text name="getFieldErrors().get('errors')"></s:text>
                </p>
                <img
                    src="${pageContext.request.contextPath}/img/liv-close-rojoM.png"
                    onclick="cerrar('mi_msj_err');">
            </div>
        </s:if>
        <s:if test="getFieldErrors().get('warning') != null">
            <div class="cuadroAmarillo" id="mi_msj_war" style="margin: 0px auto 10px auto; display: block; width: 92.5%;">
                <p>
                    <s:text name="getFieldErrors().get('warning')"></s:text>
                </p>
                <img src="${pageContext.request.contextPath}/img/liv-close-amaM.png"
                    onclick="cerrar('mi_msj_war');">
            </div>
        </s:if>
        
        <s:form id="returFrm" action="capacmkp-getCapacidadCentro.action" namespace="/Config">
            <s:hidden name="strIdCompuesto" />
            <div class="btnBack">
                <button style="float:left" class="botonRosaM" type="submit">Regresar</button>
            </div>
        </s:form>

        <div class="area2Audit">
            <div class="botonGris02Audit">Modificaciones a capacidades MKP del centro</div>

            <div class="periodoBusquedaAudit">
                <s:form id="searchByDateForm" action="capacmkp-showCapacidadesEventos.action" namespace="/Config">
                    <s:hidden name="strIdCompuesto" />
                    <div>
                        <input type="text" name="fecini" id="_fecini" class="campo" placeholder="dd/mm/yyyy" value="${fecini}" onkeypress="return onlyDelete(event);" oninput="cleanInput(this);" autocomplete="off" />
                        <span class="sepPeriodoAudit">&#8596;</span>
                        <input type="text" name="fecfin" id="_fecfin" class="campo" placeholder="dd/mm/yyyy" value="${fecfin}" onkeypress="return onlyDelete(event);" oninput="cleanInput(this);" autocomplete="off" />
                    </div>
                    <div class="btnSearchContainer">
                        <button class="botonRosaM" onclick="searchByDate()">Buscar</button>
                    </div>
                </s:form>
            </div>

            <div class="fondoFormAudit">
                <br/>
                <div id="secTabla" class="capaTablaRespAudit">
                    <table id="genericTable" role="table" class="tablaRespAudit">
                        <thead role="rowgroup">
                            <tr role="row" class="leyendaPagsD">
                                <th role="columnheader">Proveedor</th>
                                <th role="columnheader">Hub</th>
                                <th role="columnheader">Evento</th>
                                <th role="columnheader">Cantidad</th>
                                <th role="columnheader">Fecha Evento</th>
                                <th role="columnheader">Usuario</th>
                                <th role="columnheader">Nombre Usuario</th>
                                <th role="columnheader">Fecha Modificado</th>
                            </tr>
                            <s:form id="auditFilterForm" action="capacmkp-filterAudits.action" namespace="/Config">
                                <s:hidden id="strIdCompuesto" name="strIdCompuesto" />
                                <s:hidden id="filterValue" name="filterValue" />
                                <s:hidden id="filterKey" name="filterKey" />
                                <s:hidden id="fecini" name="fecini" />
                                <s:hidden id="fecfin" name="fecfin" />
                                <s:hidden id="page" name="page" />

                                <tr role="row" class="leyendaPagsD" id="rowFilters">
                                    <th role="columnheader">
                                        <input type="text" id="_3pliDesc" class="campoFiltro" maxlength="20" onkeyup="FunctionAuditFiltro(true)" oninput="myMaxLength(this,40);" onkeypress="return allExcept(event, ',');"/>
                                    </th>
                                    <th role="columnheader">
                                        <input type="text" id="hubDesc" class="campoFiltro" maxlength="40"  onkeyup="FunctionAuditFiltro(true)" oninput="myMaxLength(this,40);" onkeypress="return allExcept(event, ',');"/>
                                    </th>
                                    <th role="columnheader">
                                        <input type="text" id="tipo" class="campoFiltro" maxlength="40"     onkeyup="FunctionAuditFiltro(true)" oninput="myMaxLength(this,40);" onkeypress="return allExcept(event, ',');"/>
                                    </th>
                                    <th role="columnheader"></th>
                                    <th role="columnheader">
                                        <input type="text" id="fechaCreacion" class="campoFiltro" maxlength="40"    onkeyup="FunctionAuditFiltro(true)" oninput="myMaxLength(this,40);" onkeypress="return allExcept(event, ',');"/>
                                    </th>
                                    <th role="columnheader">
                                        <input type="text" id="usuarioId" class="campoFiltro" maxlength="40"    onkeyup="FunctionAuditFiltro(true)" oninput="myMaxLength(this,40);" onkeypress="return allExcept(event, ',');"/>
                                    </th>
                                    <th role="columnheader">
                                        <input type="text" id="nombreUsuario" class="campoFiltro" maxlength="40"    onkeyup="FunctionAuditFiltro(true)" oninput="myMaxLength(this,40);" onkeypress="return allExcept(event, ',');"/>
                                    </th>
                                    <th role="columnheader"></th>
                                </tr>
                            </s:form>
                        </thead>
                        <tbody role="rowgroup">
                            <s:iterator value="lstAudits">  
                                <tr role="row" class="renglonRegistro">
                                    <td role="cell" class="renglonCelda"><s:property value="_3pliDesc"/></td>
                                    <td role="cell" class="renglonCelda"><s:property value="hubDesc"/></td>
                                    <td role="cell" class="renglonCelda"><s:property value="tipo"/></td>
                                    <td role="cell" class="renglonCelda"><s:property value="request" escapeHtml="false" /></td>
                                    <td role="cell" class="renglonCelda"><s:property value="fechaCreacion"/></td>
                                    <td role="cell" class="renglonCelda"><s:property value="usuarioId"/></td>
                                    <td role="cell" class="renglonCelda"><s:property value="nombreUsuario"/></td>
                                    <td role="cell" class="renglonCelda"><s:property value="fechaModificada"/></td>
                                </tr>
                            </s:iterator>
                        </tbody>
                    </table>
                    <div class="auditPagginator">
                        <div id="wrapper">
                            <div id="navBefore"><img src="${pageContext.request.contextPath}/img/navbefore.png" onclick="beforePage()"></div>
                            <div id="navPage"></div>
                            <div id="navNext"><img src="${pageContext.request.contextPath}/img/navnext.png" onclick="nextPage()"></div>
                        </div>
                    </div>
                    </div>
                <br/>
                <br/>

            </div>  
            <br>                
        </div>
    </div>
</body>
</html>
