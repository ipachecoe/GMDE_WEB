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
<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-3.5.1.js"></script>
<script type="text/javascript">
    $(window).on('load', function() {
        $(".loader").fadeOut("slow");
    });
</script>
<script type="text/javascript">
    //Files selected
    var filesSelected = {};

    window.addEventListener('keydown', function(e) {
        e = e || window.event;
        if (e.keyCode == 116) {
            showLoader();
       }
    });
    
    $(document).ready(function() {
        $('#form_conci_estatus').on('keyup keypress', function(e) {
            var keyCode = e.keyCode || e.which;
            //Avoid Enter Key functionality
            if (keyCode === 13) {
                e.preventDefault();
                return false;
            }
        });
        $('#form_conci_estatus').submit(function(e) {
            let files = JSON.parse(document.getElementById('_jsonFileSelected').value);
            let fileName = Object.keys(files)[0];
            console.log("Executen submit : "+fileName)
            e.preventDefault(); // don't submit multiple times
            var formValues= $(this).serialize();
            $.post('guia-btnDownloadFiles.action', formValues, function(data){
                //Convert the Byte Data to BLOB object.
                var blob = new Blob([data], { type: "application/octetstream" });
                //Check the Browser type and download the File.
                var isIE = false || !!document.documentMode;
                if (isIE) {
                      window.navigator.msSaveBlob(blob, fileName);
                } else {
                    var url = window.URL || window.webkitURL;
                    var link = url.createObjectURL(blob);
                    var a = $("<a />");
                    a.attr("download", fileName);
                    a.attr("href", link);
                    $("body").append(a);
                    a[0].click();
                    $("body").remove(a);
                }
                hideLoader();
                return false;
            });
        });
    });

    function selectFile(fileName, ckb){
        filesSelected[fileName] = ckb.checked;
    }

    function btnDownloadFile(fileName){
        showLoader();
        console.log("Downloading file : "+fileName)
        let fs = {}
        fs[fileName] = true;
        document.getElementById('_jsonFileSelected').value = JSON.stringify(fs);
        document.getElementById('form_conci_estatus').dispatchEvent(new Event('submit'));
    }

    function btnDeleteFile(fileName){
        showLoader();
        var fs = {}
        fs[fileName] = true;
        document.getElementById('_jsonFileSelected').value = JSON.stringify(fs);
        document.getElementById('form_conci_estatus').action = 'guia-btnDeleteFiles.action';
        document.getElementById('form_conci_estatus').submit();
    }

    function btnDeleteSelectedFiles(){
        showLoader();
        document.getElementById('_jsonFileSelected').value = JSON.stringify(filesSelected);
        document.getElementById('form_conci_estatus').action = 'guia-btnDeleteFiles.action';
        document.getElementById('form_conci_estatus').submit();
    }

    function btnDownloadSelectedFiles(){
        showLoader();
        console.log(filesSelected);
        hideLoader();
        for (const [key, value] of Object.entries(filesSelected)) {
            if(!value){
                console.log("No se manda");
                continue;
            }
            console.log("Si se manda")
            btnDownloadFile(key);
        }
    }
</script>
<style>
@media
screen
and
(max-device-width:
767px)
{
td:nth-of-type(1):before {
	content: "";
}

td:nth-of-type(2):before {
	content: "3PL";
}

td:nth-of-type(3):before {
	content: "Fecha de carga";
}

td:nth-of-type(4):before {
	content: "Usuario";
}

td:nth-of-type(5):before {
	content: "Acciones";
}
}
</style>
</head>
<body>
    <div class="loader"></div>
    <%@include file="/jsp/menu.jsp"%>
    <!--section id="content" -->
    <div class="area">
        <!-- Ruta actual -->
        <div class="lt11grisD">
            <ul class="tituloDesktop">
                <li>Gu&iacute;as
                <li>
                <li>&nbsp;&gt;&nbsp;</li>
                <li>Conciliaci&oacute;n 3PL</li>
            </ul>
        </div>
        <!-- notificaciones -->
        <s:if test="getFieldErrors().get('OK') != null">
            <div class="cuadroVerde" id="mi_msj_ok">
                <p>
                    <s:text name="getFieldErrors().get('OK')">
                    </s:text>
                </p>
                <img src="${pageContext.request.contextPath}/img/liv-close-verdeM.png" onclick="cerrar('mi_msj_ok');">
            </div>
        </s:if>
        <s:if test="getFieldErrors().get('errors') != null">
            <div class="cuadroRojo" id="mi_msj_err">
                <p>
                    <s:text name="getFieldErrors().get('errors')"></s:text>
                </p>
                <img src="${pageContext.request.contextPath}/img/liv-close-rojoM.png" onclick="cerrar('mi_msj_err');">
            </div>
        </s:if>
        <div class="secBotonesUp">
            <button class="botonRosaX" id="btnDescargaAllSelected" type="button" onclick="btnDownloadSelectedFiles();">Descargar seleccionados</button>
            <button class="botonGrisX" id="btnEliminaAllSelected" type="button" onclick="btnDeleteSelectedFiles();">Eliminar seleccionados</button>
        </div>
        <!-- Titulo tabla movile -->
        <div class="botonGris02M">Concilaci&oacute;n 3PL</div>
        <s:form id="form_conci_estatus" namespace="/Guia" onsubmit="showLoader();" method="post">
            <s:hidden name="jsonFilesSelected" id="_jsonFileSelected"></s:hidden>
            <div class="area2">
                <!-- Titulo tabla Desktop -->
                <div class="botonGris02">Conciliaci&oacute;n 3PL</div>
                <div class="fondoForm">
                    <br>
                    <div id="secTabla" class="capaTablaResp">
                        <table id="genericTable" role="table" class="tablaResp">
                            <thead role="rowgroup">
                                <tr role="row" class="leyendaPagsD">
                                    <th role="columnheader">Selecci&oacute;n</th>
                                    <th role="columnheader">3PL</th>
                                    <th role="columnheader">Fecha de carga</th>
                                    <th role="columnheader">Usuario</th>
                                    <th role="columnheader">Acciones</th>
                                </tr>
                                <tr role="row" class="leyendaPagsD">
                                    <th role="columnheader"></th>
                                    <th role="columnheader">
                                        <input id="3PL_filtro" type="text" class="campoFiltro" maxlength="10" onkeyup="FunctionFiltro(1, this.id)" oninput="myMaxLength(this,10);" onkeypress="return onlyAlfaNumerics(event);" />
                                    </th>
                                    <th role="columnheader">
                                        <input id="E3PL_filtro" type="text" class="campoFiltro" maxlength="10" onkeyup="FunctionFiltro(2, this.id)" oninput="myMaxLength(this,10);" onkeypress="return onlyAlfaNumerics(event);" />
                                    </th>
                                    <th role="columnheader">
                                        <input id="E4PL_filtro" type="text" class="campoFiltro" maxlength="10" onkeyup="FunctionFiltro(3, this.id)" oninput="myMaxLength(this,10);" onkeypress="return onlyAlfaNumerics(event);" />
                                    </th>
                                    <th role="columnheader"></th>
                                </tr>
                            </thead>
                            <tbody role="rowgroup">
                                <s:iterator value="cfs" var="files">
                                    <tr role="row" class="renglonRegistro">
                                        <td role="cell" class="renglonCelda" style="text-align: center;">
                                            <input type="checkbox" id='sel_${files._3PLUserId}' name='nameSel_${files._3PLUserId}' class="ckbPriv" onclick="selectFile('${files.fileName}', this)" />
                                        </td>
                                        <td role="cell" class="renglonCelda">${files._3pl._3PLNombre}</td>
                                        <td role="cell" class="renglonCelda">
                                            <s:property value="uploadDate" />
                                        </td>
                                        <td role="cell" class="renglonCelda">
                                            <s:property value="_3PLUserId" />
                                        </td>
                                        <td role="cell" class="renglonCelda" style="text-align: center;">
                                            <button class="botonRosaMForTable" id="btnDescargar" type="button" onclick="btnDownloadFile('${files.fileName}');">Descargar</button>
                                            <button class="botonGrisMForTable" id="btnEliminar" type="button" onclick="btnDeleteFile('${files.fileName}');">Eliminar</button>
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
        </s:form>
    </div>
</body>
</html>