<%@ taglib prefix="s" uri="/struts-tags"%>
<%@ taglib  uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
</head>
<body>
    <s:form name="frm-gi" id="frm-gi" action="gi-initCostoVolumetrico" namespace="/mkp/GI" method="post" onsubmit="showLiverpoolLoader();">
        <s:hidden name="changes" id="hdn-changes"></s:hidden>
        <s:hidden id="hdn-deleteSelected"></s:hidden>
        <s:hidden id="jsonTableFilter" name="jsonTableFilter" />
    
        <div class="card livTable">
            <div class="card-header livTable-header">
                Configuraci&oacute;n de costos volum&eacute;tricos
            </div>
            <div class="card-body livTable-body">
                <div class="livTable-bodyBtns mb-4">
                    <div class="gi-costvol-file">
                        <label for="formFileSm" class="form-label">Lista de costos</label>
                        <s:file id="fileCostos" name="file" class="form-control" onchange="onchageFile(this)" />
                    </div>
                    <div class="gi-costvol-acciones-white-space">
                    </div>
                    <div class="gi-costvol-acciones-buttons">
                        <button class="btn btn-Liv livHide" 
                                id="btn-saveListaCostos"
                                type="button" 
                                data-bs-toggle="modal" 
                                data-bs-target="#mdl-confSaveListaCostos"
                                disabled="disabled">
                            <i class="bi bi-floppy"></i> Cargar Lista De Costos
                        </button>
                        <button class="btn btn-Liv livHide" 
                                id="btn-save"
                                type="button" 
                                data-bs-toggle="modal" 
                                data-bs-target="#mdl-confSaveChange"
                                disabled="disabled">
                            <i class="bi bi-floppy"></i> Guardar 
                        </button>
                        <button class="btn btn-Liv2" id="btn-new" onclick="enableSaveButton();" type="button" data-bs-toggle="collapse" data-bs-target=".thNuevoRegistro" aria-expanded="false" aria-controls="thNuevoRegistro">
                            <i class="bi bi-plus-lg" id="btn-new-icon"></i> Nuevo
                        </button>
                    </div>
                </div>
                <table id="cosVolTable" class="table">
                    <thead>
                        <tr class="orderingHeader">
                            <th style="vertical-align: middle;" onclick="swtichOrdering('_3plsid')">Paquetera</th>
                            <th style="vertical-align: middle;" onclick="swtichOrdering('volumenMin')">Vol&uacute;men Min</th>
                            <th style="vertical-align: middle;"></th>
                            <th style="vertical-align: middle;" onclick="swtichOrdering('volumenMax')">Vol&uacute;men Max</th>
                            <th style="vertical-align: middle;"></th>
                            <th onclick="swtichOrdering('costoLocal')">Local</th>
                            <th onclick="swtichOrdering('costoForaneo')">Foraneo</th>
                            <th style="vertical-align: middle; width: 5em;"><i class="bi bi-tools"></i></th>
                        </tr>
                        <tr id = "head_ordering">
                            <th onclick="swtichOrdering('_3plsid')">
                                <i id="ordig__3plsid" class="orderingIcon orderingNone bi"></i>
                            </th>
                            <th onclick="swtichOrdering('volumenMin')">
                                <i id="ordig_volumenMin" class="orderingIcon orderingNone bi"></i>
                            </th>
                            <th></th>
                            <th onclick="swtichOrdering('volumenMax')">
                                <i id="ordig_volumenMax" class="orderingIcon orderingNone bi"></i>
                            </th>
                            <th></th>
                            <th onclick="swtichOrdering('costoLocal')">
                                <i id="ordig_costoLocal" class="orderingIcon orderingNone bi"></i>
                            </th>
                            <th onclick="swtichOrdering('costoForaneo')">
                                <i id="ordig_costoForaneo" class="orderingIcon orderingNone bi"></i>
                            </th>
                            <th></th>
                        </tr>
                        <tr id = "head_filter">
                            <th>
                                <div class="custom-select-container" id="slct_3plsid">
                                    <input type="hidden" id="fltr__3plsid" name="_3plsid" oninput="loadRecords(true, false)" />
							        <div class="select-header">
							            <span class="selected-options-label">Selecciona opciones</span>
							            <i class="bi bi-chevron-down"></i>
							        </div>
						            <div class="options-container">
						                <div class="option">
                                            <span data-plId="">-- TODOS --</span>
                                        </div>
							            <s:iterator value="#attr.LST_3PL" var="pl" status="rowStatus">
							            <div class="option">
							                <input type="checkbox" value="${pl.get_3PLID()}" id="opt-${pl.get_3PLID()}">
							                <span data-plId="${pl.get_3PLID()}">${pl.get_3PLID()}-${pl.get_3PLNombre()}</span>
							            </div>
							            </s:iterator>
						            </div>
							    </div>
                            </th>
                            <th>
                                <div class="input-group">
                                    <input 
                                        type="text"
                                        name="volumenMin" 
                                        oninput="loadRecords(true, true)"
                                        class="form-control"
                                        oninput="allowInteger(3,event);"
                                        id="fltr_volumenMin">
                                </div>
                            </th>
                            <th></th>
                            <th>
                                <div class="input-group">
                                    <input 
                                        type="text" 
                                        name="volumenMax"
                                        oninput="loadRecords(true, true)"
                                        class="form-control"
                                        oninput="allowInteger(3,event);"
                                        id="fltr_volumenMax">
                                </div>
                            </th>
                            <th></th>
                            <th>
                                <div class="input-group">
                                    <input 
                                        type="text" 
                                        name="costoLocal"
                                        oninput="loadRecords(true, true)"
                                        class="form-control"
                                        oninput="allowDecimal(4,2,event);"
                                        id="fltr_costoLocal">
                                </div>
                            </th>
                            <th>
                                <div class="input-group">
                                    <input 
                                        type="text" 
                                        name="costoForaneo"
                                        oninput="loadRecords(true, true)"
                                        class="form-control"
                                        oninput="allowDecimal(4,2,event);"
                                        id="fltr_costoForaneo">
                                </div>
                            </th>
                            <th></th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr id="tr-nuevo-0">
                            <td>
                                <div class="collapse thNuevoRegistro">
			                        <div class="custom-select-container" id="slct__3plNew-0">
	                                    <input type="hidden" id="_3pl-iptCbx-costvol-nuevo-0" data-fila="nuevo-0" />
	                                    <div class="select-header">
	                                        <span class="selected-options-label">Selecciona uno</span>
	                                        <i class="bi bi-chevron-down"></i>
	                                    </div>
	                                    <div class="options-container">
	                                        <s:iterator value="#attr.LST_3PL" var="pl" status="rowStatus">
	                                        <div class="option">
	                                            <span data-plId="${pl.get_3PLID()}">${pl.get_3PLID()}-${pl.get_3PLNombre()}</span>
	                                        </div>
	                                        </s:iterator>
	                                    </div>
	                                </div>
		                        </div>
                            </td>
                            <td>
                                <div class="collapse thNuevoRegistro">
	                                <input 
	                                    type="text" 
	                                    class="form-control"
	                                    oninput="allowInteger(3,event);"
	                                    data-fila="nuevo-0"
	                                    id="min-iptTxt-costvol-nuevo-0">
                                </div>
                            </td>
                            <td>
                                <div class="collapse thNuevoRegistro">
                                    a
                                </div>
                            </td>
                            <td>
                                <div class="collapse thNuevoRegistro">
                                    <input 
                                        type="text" 
                                        class="form-control"
                                        oninput="allowInteger(3,event);"
                                        data-fila="nuevo-0"
                                        id="max-iptTxt-costvol-nuevo-0">
                                </div>
                            </td>
                            <td>
                                <div class="collapse thNuevoRegistro">
                                    KG
                                </div>
                            </td>
                            <td>
                                <div class="collapse thNuevoRegistro">
                                    <div class="input-group gi-costvol-local">
                                        <span class="input-group-text">$</span>
                                        <input 
                                            type="text" 
                                            class="form-control"
                                            data-fila="nuevo-0"
                                            oninput="allowDecimal(4,2,event);" 
                                            id="local-iptTxt-costvol-nuevo-0">
                                    </div>
                                </div>
                            </td>
                            <td>
                                <div class="collapse thNuevoRegistro">
                                    <div class="input-group gi-costvol-foraneo">
                                        <span class="input-group-text">$</span>
                                        <input 
                                            type="text" 
                                            data-fila="nuevo-0"
                                            class="form-control"
                                            oninput="allowDecimal(4,2,event);" 
                                            id="foraneo-iptTxt-costvol-nuevo-0">
                                    </div>
                                </div>
                            </td>
                            <td>
                                <div class="collapse thNuevoRegistro">
	                                <div class="gi-costvol-acciones-new-record"> 
	                                    <a id="addNewRow-0" onclick="addNewRecord(this.parentElement.parentElement.parentElement.parentElement)">
	                                        <i class="bi bi-plus-circle"></i>
	                                    </a>
	                                    <a id="removeNewRow-0" onclick="removeNewRecord(this.parentElement.parentElement.parentElement.parentElement)" style="display: none">
	                                        <i class="bi bi-dash-circle"></i>
	                                    </a>
	                                </div>
                                </div>
                            </td>
                        </tr>
                        <s:iterator value="#attr.LST_COSTVOL" var="cv" status="rowStatus">
                            <tr id = "tr-${rowStatus.getIndex()}" class="livTable-record">
                                <td>${cv.get_3PLID()} - ${cv.get_3PLDescripcion()}</td>
                                <td>${cv.getVolumenMin()}</td>
                                <td>a</td>
                                <td>${cv.getVolumenMax()}</td>
                                <td>KG</td>
                                <td>
                                    <div class="input-group gi-costvol-local">
                                        <div class="input-group gi-costvol-local">
                                            <span class="input-group-text">$</span>
                                            <input 
                                                type="text" 
                                                class="form-control" 
                                                name="cv.costoLocal" 
                                                data-fila="${cv.get_3PLID()}-${cv.getVolumenMin()}-${cv.getVolumenMax()}"
                                                oninput="allowDecimal(4,2,event);"
                                                value="${cv.getCostoLocal()}"
                                                id="local-iptTxt-costvol-${rowStatus.getIndex()}">
                                        </div>
                                    </div>
                                </td>
                                <td>
                                    <div class="input-group gi-costvol-foraneo">
                                        <div class="input-group gi-costvol-foraneo">
                                            <span class="input-group-text">$</span>
                                            <input 
                                                type="text" 
                                                class="form-control" 
                                                name="cv.costoForaneo" 
                                                data-fila="${cv.get_3PLID()}-${cv.getVolumenMin()}-${cv.getVolumenMax()}"
                                                oninput="allowDecimal(4,2,event);"
                                                value="${cv.getCostoForaneo()}"
                                                id="foraneo-iptTxt-costvol-${rowStatus.getIndex()}">
                                        </div>
                                    </div>
                                </td>
                                <td>
                                    <div class="gi-costvol-acciones-delete-row"> 
                                        <a onclick="selectDelete(event)" data-bs-toggle="modal" data-bs-target="#mdl-confDeleteChange" id="${cv.getVolumenMin()}-${cv.getVolumenMax()}-${cv.get_3PLID()}">
                                            <i class="bi bi-trash" id="${cv.getVolumenMin()}-${cv.getVolumenMax()}-${cv.get_3PLID()}"></i>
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
        <div id="confSaveListaCostos" style="display: none">
            Se eliminaran todos los costos existentes de los proveedores que vengan en la lista.
            <h5 class="modal-title" id="staticBackdropLabel">
                <br />
                ¿Desea guardar la lista de costos?
            </h5>
        </div>
        <div id="confDeleteChange" style="display: none">
            <h5 class="modal-title" id="staticBackdropLabel">
                ¿Desea eliminar el registro?
            </h5>
        </div>
        <div id="confListaCostos" style="display: none" class="mdl-confListaCostos">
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
    <script type="text/javascript" src="${pageContext.request.contextPath}/mkp/gi/js/costo-volumetrico.js"></script>
    <script type="text/javascript" src="${pageContext.request.contextPath}/mkp/gi/js/confirm-dialog.js"></script>
    <script type="text/javascript" src="${pageContext.request.contextPath}/mkp/gi/js/select.js"></script>
    <script>
	    document.addEventListener('DOMContentLoaded', function() {
	    	addModalDialog("confSaveChange", "Confirmaci&oacute;n", "saveChanges")
	        addModalDialog("confDeleteChange", "Confirmaci&oacute;n", "saveDelete" );
	        addModalDialog("confSaveListaCostos", "Confirmaci&oacute;n", "saveListaCostos" );
	        addModalDialogConfirm("confListaCostos", "Resultado");
	        addSelectComponente("slct_3plsid");
	        addSelectComponente("slct__3plNew-0");
	    });
    </script>
    <c:if test="${erroresFile != null && !erroresFile.isEmpty()}">
        <script>
	        document.addEventListener('DOMContentLoaded', function() {
	        	var miModalElement = document.getElementById('mdl-confListaCostos');
	            var miModal = new bootstrap.Modal(miModalElement);
	            miModal.show();
	        });
        </script>
    </c:if>
</body>
</html>