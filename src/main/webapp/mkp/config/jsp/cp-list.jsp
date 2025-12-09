<%@ taglib prefix="s" uri="/struts-tags"%>
<%@ taglib  uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
</head>
<body>
    <s:form name="frm-mkp" id="frm-mkp" namespace="/mkp/conf" method="post" onsubmit="showLiverpoolLoader();">
        <s:hidden name="changes" id="hdn-changes"></s:hidden>
        <s:hidden id="hdn-selected"></s:hidden>
        <s:hidden id="jsonTableFilter" name="jsonTableFilter" />
    
        <div class="card livTable">
            <div class="card-header livTable-header">
                Configuraci&oacute;n de c&oacute;digos postales para MKP
            </div>
            <div class="card-body livTable-body">
                <div class="livTable-bodyBtns mb-4">
                    <div class="mkp-cp-file">
                        <label for="formFileSm" class="form-label">Lista de c&oacute;digos postales</label>
                        <s:file id="fileCPs" name="file" class="form-control" onchange="onchageFile(this)" />
                    </div>
                    <div class="livTable-bodyBtns-white-space">
                    </div>
                    <div class="gi-costvol-acciones-buttons" style="align-content: center;">
                        <button class="btn btn-Liv livHide" 
                                id="btn-saveListaCps"
                                type="button" 
                                data-bs-toggle="modal" 
                                data-bs-target="#mdl-confSaveListaCPs"
                                disabled="disabled">
                            <i class="bi bi-floppy"></i> Cargar Lista De Codigos Postales
                        </button>
                        <button class="btn btn-Liv2" id="btn-new" onclick="goToCreate();" type="button" >
                            Nuevo
                        </button>
                    </div>
                </div>
                <table id="cpTable" class="table">
                    <thead>
                        <tr class="orderingHeader">
                            <th style="vertical-align: middle;" onclick="swtichOrdering('cpID')">CP</th>
                            <th style="vertical-align: middle;" onclick="swtichOrdering('cpAsentamiento')">Asentamiento</th>
                            <th style="vertical-align: middle;" onclick="swtichOrdering('cpMunicipio')">Municipio</th>
                            <th onclick="swtichOrdering('cpCiudad')">Ciudad</th>
                            <th onclick="swtichOrdering('cpEstado')">Estado</th>
                            <th onclick="swtichOrdering('cpPais')">Pa&iacute;s</th>
                            <th onclick="swtichOrdering('cpTipo')">Tipo CP</th>
                            <th style="vertical-align: middle; width: 5em;"><i class="bi bi-tools"></i></th>
                        </tr>
                        <tr id = "head_ordering">
                            <th onclick="swtichOrdering('cpID')">
                                <i id="ordig_cpID" class="orderingIcon orderingNone bi"></i>
                            </th>
                            <th onclick="swtichOrdering('cpAsentamiento')">
                                <i id="ordig_cpAsentamiento" class="orderingIcon orderingNone bi"></i>
                            </th>
                            <th onclick="swtichOrdering('cpMunicipio')">
                                <i id="ordig_cpMunicipio" class="orderingIcon orderingNone bi"></i>
                            </th>
                            <th onclick="swtichOrdering('cpCiudad')">
                                <i id="ordig_cpCiudad" class="orderingIcon orderingNone bi"></i>
                            </th>
                            <th onclick="swtichOrdering('cpEstado')">
                                <i id="ordig_cpEstado" class="orderingIcon orderingNone bi"></i>
                            </th>
                            <th onclick="swtichOrdering('cpPais')">
                                <i id="ordig_cpPais" class="orderingIcon orderingNone bi"></i>
                            </th>
                            <th onclick="swtichOrdering('cpTipo')">
                                <i id="ordig_cpTipo" class="orderingIcon orderingNone bi"></i>
                            </th>
                            <th></th>
                        </tr>
                        <tr id = "head_filter">
                            <th>
                                <div class="input-group">
                                    <input 
                                        type="text"
                                        name="cpID" 
                                        oninput="loadRecords(true, true)"
                                        class="form-control"
                                        oninput="allowInteger(5,event);"
                                        id="fltr_cpID">
                                </div>
                            </th>
                            <th>
                                <div class="input-group">
                                    <input 
                                        type="text" 
                                        name="cpAsentamiento"
                                        oninput="loadRecords(true, true)"
                                        class="form-control"
                                        id="fltr_cpAsentamiento">
                                </div>
                            </th>
                            <th>
                                <div class="input-group">
                                    <input 
                                        type="text" 
                                        name="cpMunicipio"
                                        oninput="loadRecords(true, true)"
                                        class="form-control"
                                        oninput="allowDecimal(4,2,event);"
                                        id="fltr_cpMunicipio">
                                </div>
                            </th>
                            <th>
                                <div class="input-group">
                                    <input 
                                        type="text" 
                                        name="cpCiudad"
                                        oninput="loadRecords(true, true)"
                                        class="form-control"
                                        id="fltr_cpCiudad">
                                </div>
                            </th>
                            <th>
                                <div class="input-group">
                                    <input 
                                        type="text" 
                                        name="cpEstado"
                                        oninput="loadRecords(true, true)"
                                        class="form-control"
                                        id="fltr_cpEstado">
                                </div>
                            </th>
                            <th>
                                <div class="input-group">
                                    <input 
                                        type="text" 
                                        name="cpPais"
                                        oninput="loadRecords(true, true)"
                                        class="form-control"
                                        id="fltr_cpPais">
                                </div>
                            </th>
                            <th>
                                <div class="input-group">
                                    <input 
                                        type="text" 
                                        name="cpTipo"
                                        oninput="loadRecords(true, true)"
                                        class="form-control"
                                        id="fltr_cpTipo">
                                </div>
                            </th>
                            <th></th>
                        </tr>
                    </thead>
                    <tbody>
                        <s:iterator value="#attr.LST_CP" var="cp" status="rowStatus">
                            <tr id = "tr-${rowStatus.getIndex()}" class="livTable-record">
                                <td>${cp.getCpID()}</td>
                                <td>${cp.getCpAsentamiento()}</td>
                                <td>${cp.getCpMunicipio()}</td>
                                <td>${cp.getCpCiudad()}</td>
                                <td>${cp.getCpEstado()}</td>
                                <td>${cp.getCpPais()}</td>
                                <td>${cp.getCpTipo()}</td>
                                <td>
                                    <div class="gi-costvol-acciones-delete-row">
                                        <a onclick="goToEdit(event)" id="${cp.getCpID()}">
                                            <i class="bi bi-pencil-square" id="${cp.getCpID()}"></i>
                                        </a>
                                        <a onclick="selectDelete(event)" data-bs-toggle="modal" data-bs-target="#mdl-confDeleteChange" id="${cp.getCpID()}">
                                            <i class="bi bi-trash" id="${cp.getCpID()}"></i>
                                        </a>
                                    </div>
                                </td>
                            </tr>
                        </s:iterator>
                    </tbody>
                </table>
                <div class="livTable-bodyFooter mb-4">
                    <div class="livTable-currentPageContainer">
                        <div class="livTable-currentPage">
                            <div id="navBefore" onclick="beforePage()"><i class="bi bi-chevron-compact-left"></i></div>
                            <div id="navPage"></div>
                            <div id="navNext" onclick="nextPage()"><i class="bi bi-chevron-compact-right"></i></div>
                        </div>
                    </div>
                    <div class="livTable-pageRows">
                        <select id="rowsSelected" oninput="loadRecords(true, false)" class="form-select">
                            <option selected="selected">5</option>
                            <option>10</option>
                            <option>30</option>
                            <option>50</option>
                        </select>
                    </div>
                </div>
            </div>
        </div>
        <!-- Modal -->
        <div id="confSaveChange" style="display: none">
            <h5 class="modal-title" id="staticBackdropLabel">
                ¿Desea guardar los cambios?
            </h5>
        </div>
        <div id="confSaveListaCPs" style="display: none">
            Se eliminaran todos los codigos postales existentes que vengan en la lista.
            <h5 class="modal-title" id="staticBackdropLabel">
                <br />
                ¿Desea guardar la lista de codigos postales?
            </h5>
        </div>
        <div id="confDeleteChange" style="display: none">
            <h5 class="modal-title" id="staticBackdropLabel">
                ¿Desea eliminar el registro?
            </h5>
        </div>
        <div id="confListaCPs" style="display: none" class="mdl-confListaCPs">
            <table id="genericTable" role="table" class="rps-table">
                <tbody role="rowgroup">
                    <s:iterator value="erroresFile" var="line">
                        <tr role="row" class="renglonRegistro">
                            <td role="cell" class="renglonCelda textAlignLeft"> 
                                ${line}
                            </td>
                        </tr>
                    </s:iterator>
                </tbody>
            </table>
        </div>
    </s:form>
    <script type="text/javascript" src="${pageContext.request.contextPath}/mkp/config/js/cp.js"></script>
    <script type="text/javascript" src="${pageContext.request.contextPath}/mkp/gi/js/confirm-dialog.js"></script>
    <script>
        document.addEventListener('DOMContentLoaded', function() {
            addModalDialog("confDeleteChange", "Confirmaci&oacute;n", "saveDelete" );
            addModalDialog("confSaveListaCPs", "Confirmaci&oacute;n", "saveListaCPs" );
            addModalDialogConfirm("confListaCPs", "Resultado");
        });
    </script>
    <c:if test="${erroresFile != null && !erroresFile.isEmpty()}">
        <script>
            document.addEventListener('DOMContentLoaded', function() {
                var miModalElement = document.getElementById('mdl-confListaCPs');
                var miModal = new bootstrap.Modal(miModalElement);
                miModal.show();
            });
        </script>
    </c:if>
</body>
</html>