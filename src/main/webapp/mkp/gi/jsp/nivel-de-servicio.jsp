<%@ taglib prefix="s" uri="/struts-tags"%>
<!DOCTYPE html>
<html lang="es">
<head>
</head>
<body>
    <s:form name="frm-gi" id="frm-gi" action="gi-initNivServ" namespace="/mkp/GI" method="post" onsubmit="showLiverpoolLoader();">
        <s:hidden name="changes" id="hdn-changes"></s:hidden>
    
        <div class="card livTable">
            <div class="card-header livTable-header">
                Configuraci&oacute;n de nivel de servicio para la generaci&oacute;n de gu&iacute;as inteligentes
            </div>
            <div class="card-body livTable-body">
                <div class="livTable-bodyBtns mb-2">
                    <div class="gi-nivserv-acciones-white-space"></div>
                    <button class="btn btn-Liv livHide" 
                            id="btn-save"
                            type="button" 
                            data-bs-toggle="modal" 
                            data-bs-target="#mdl-confSaveChange"
                            disabled>
                        <i class="bi bi-floppy"></i> Guardar 
                    </button>
                    <button class="btn btn-Liv2" id="btn-new" onclick="enableSaveButton();" type="button" data-bs-toggle="collapse" data-bs-target=".thNuevoRegistro" aria-expanded="false" aria-controls="thNuevoRegistro">
                        <i class="bi bi-plus-lg" id="btn-new-icon"></i> Nuevo
                    </button>
                </div>
                <table id="nivServTable" class="table">
                    <thead>
                        <tr>
                            <th scope="col">Estatus</th>
                            <th scope="col">Paqueter&iacute;a</th>
                            <th scope="col">Puntaje evaluaci&oacute;n</th>
                            <th scope="col">Ranking</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr id="tr-newRecord">
                            <td>
                                <div class="collapse thNuevoRegistro">
                                    <input 
                                        class="form-check-input" 
                                        type="checkbox" 
                                        value="false"
                                        onclick="this.value = this.checked ? 'true' : 'false';" 
                                        id="iptCkb-nivserv-estatus-nuevo"  />
                                </div>
                            </td>
                            <td>
                                <div class="collapse thNuevoRegistro">
                                    <s:select  
                                        id="iptCbx-nivserv-3pl-nuevo" 
                                        cssClass="form-select"
                                        list="lst3PLsNivServ" 
                                        listKey="_3PLID" 
                                        listValue="_3PLNombre" 
                                        headerKey="" 
                                        headerValue="-- SELECIONA UNO --" />
                                </div>
                            </td>
                            <td>
                                <div class="collapse thNuevoRegistro">
                                    <div class="input-group gi-nivserv-puntaje">
                                        <input 
                                            type="text" 
                                            class="form-control"
                                            oninput="allowDecimal(3,2,event);" 
                                            id="iptTxt-nivserv-puntaje-nuevo">
                                        <span class="input-group-text">%</span>
                                    </div>
                                </div>
                            </td>
                            <td>
                                <div class="collapse thNuevoRegistro">
                                    #
                                </div>
                            </td>
                        </tr>
                        <s:iterator value="#attr.LST_NIVSERV" var="ns" status="rowStatus">
                            <tr id = "tr-${rowStatus.getIndex()}">
                                <td>
                                    <input 
                                        class="form-check-input" 
                                        type="checkbox" 
                                        value="${ns.getEstatus() ? 'true' : 'false'}"
                                        onclick="this.value = this.checked ? 'true' : 'false';"
                                        name="ns.estatus"  
                                        alt="${ns.get_3PLID().substring(0,ns.get_3PLID().indexOf('-'))}"
                                        id="iptCkb-nivserv-estatus-${rowStatus.getIndex()}"
                                        ${ns.getEstatus() ? 'checked' : ''} >
                                </td>
                                <td>${ns.get_3PLID()}</td>
                                <td>
                                    <div class="input-group gi-nivserv-puntaje">
                                        <input 
                                            type="text" 
                                            class="form-control" 
                                            name="ns.puntaje" 
                                            alt="${ns.get_3PLID().substring(0,ns.get_3PLID().indexOf('-'))}"
                                            oninput="allowDecimal(3,2,event);"
                                            value="${ns.getPuntaje()}"
                                            id="iptTxt-nivserv-puntaje-${rowStatus.getIndex()}">
                                        <span class="input-group-text">%</span>
                                    </div>
                                </td>
                                <td id="td-nivserv-ranking-${rowStatus.getIndex()}">${rowStatus.getIndex() + 1}</td>
                            </tr>
                        </s:iterator>
                    </tbody>
                </table>
            </div>
        </div>
        <!-- Modal -->
        <div class="modal fade" id="mdl-confSaveChange" data-bs-backdrop="static" data-bs-keyboard="false" tabindex="-1" aria-labelledby="mdl-confSaveChangeLabel" aria-hidden="true">
          <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content">
              <div class="modal-header">
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
              </div>
              <div class="modal-body">
                <h5 class="modal-title" id="staticBackdropLabel">
                    Desea guardar los cambios
                </h5>
              </div>
              <div class="modal-footer livModal-buttons">
                <button type="button" class="btn btn-Liv2" data-bs-dismiss="modal">Cancelar</button>
                <button type="button" class="btn btn-Liv" onclick="saveChanges();">S&iacute;</button>
              </div>
            </div>
          </div>
        </div>
    </s:form>
    <script type="text/javascript" src="${pageContext.request.contextPath}/mkp/gi/js/nivel-de-servicio.js"></script>
</body>
</html>