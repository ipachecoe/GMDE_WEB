<%@ taglib prefix="s" uri="/struts-tags"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<!DOCTYPE html>
<html lang="es">
<head>
</head>
<body>
	<s:form name="frm-mkp" id="frm-mkp" action="gi-initCostoVolumetrico"
		namespace="/mkp/" method="post" onsubmit="showLiverpoolLoader();">
		<s:hidden name="changes" id="hdn-changes"></s:hidden>
		<s:hidden id="hdn-selected"></s:hidden>
		<s:hidden id="jsonTableFilter" name="jsonTableFilter" />

		<div class="card livForm">
			<div class="card-header ">C&oacute;digo Postal</div>
			<div class="card-body">
				<div class="form-group">
					<label for="cpID">* C&oacute;digo Postal</label> 
					<s:textfield type="text" class="form-control" id="cpID" name="cpSelected.cpID" /> 
				</div>
				<div class="form-group">
                    <label for="cpAsentamiento">Asentamiento</label> 
                    <s:textfield type="text" class="form-control" id="cpAsentamiento" name="cpSelected.cpAsentamiento" /> 
                </div>
                <div class="form-group">
                    <label for="cpMunicipio">Municipio</label> 
                    <s:textfield type="text" class="form-control" id="cpMunicipio" name="cpSelected.cpMunicipio" /> 
                </div>
                <div class="form-group">
                    <label for="cpCiudad">Ciudad</label> 
                    <s:textfield type="text" class="form-control" id="cpCiudad" name="cpSelected.cpCiudad" /> 
                </div>
                <div class="form-group">
                    <label for="cpEstado">* Estado</label> 
                    <div class="custom-select-container" id="slct_estado">
                        <s:textfield type="hidden" id="estado-iptCbx-cp" name="cpSelected.cpEstado" />
                        <div class="select-header">
                            <span class="selected-options-label">Selecciona uno</span>
                            <i class="bi bi-chevron-down"></i>
                        </div>
                        <div class="options-container">
                            <s:iterator value="#attr.LST_ESTADOS" var="edo" status="rowStatus">
                            <div class="option">
                                <span data-plId="${edo.get('nombre')}">${edo.get('nombre')}</span>
                            </div>
                            </s:iterator>
                        </div>
                    </div>
                </div>
                <div class="form-group">
                    <label for="cpPais">* Pa&iacute;s</label> 
                    <div class="custom-select-container" id="slct_pais">
                        <s:textfield type="hidden" id="pais-iptCbx-cp" name="cpSelected.cpPais" />
                        <div class="select-header">
                            <span class="selected-options-label">Selecciona uno</span>
                            <i class="bi bi-chevron-down"></i>
                        </div>
                        <div class="options-container">
                            <s:iterator value="#attr.LST_PAISES" var="p" status="rowStatus">
                            <div class="option">
                                <span data-plId="${p.get('nombre')}">${p.get('nombre')}</span>
                            </div>
                            </s:iterator>
                        </div>
                    </div> 
                </div>
                <div class="form-group">
                    <label for="cpTipo">* Tipo</label> 
                    <div class="custom-select-container" id="slct_tipo">
                        <s:textfield type="hidden" id="tipo-iptCbx-cp" name="cpSelected.cpTipo" />
                        <div class="select-header">
                            <span class="selected-options-label">Selecciona uno</span>
                            <i class="bi bi-chevron-down"></i>
                        </div>
                        <div class="options-container">
                            <div class="option">
                                <span data-plId="RURAL">RURAL</span>
                            </div>
                            <div class="option">
                                <span data-plId="URBANO">URBANO</span>
                            </div>
                        </div>
                    </div>  
                </div>
                <hr />
                <div class="livForm-buttonContainer">
                    <button class="btn btn-Liv2" onclick="goToReturn();" type="button">
                        <i class="bi bi-arrow-return-left"></i> Regresar
                    </button>
	                <button class="btn btn-Liv" 
	                         id="btn-save"
	                         type="button" 
	                         data-bs-toggle="modal" 
	                         data-bs-target="#mdl-confSaveChange">
	                     <i class="bi bi-floppy"></i> Guardar 
	                 </button>
                 </div>
			</div>
		</div>
		<!-- Modal -->
		<div id="confSaveChange" style="display: none">
			<h5 class="modal-title" id="staticBackdropLabel">¿Desea guardar los cambios?</h5>
		</div>
	</s:form>
	<script type="text/javascript"
		src="${pageContext.request.contextPath}/mkp/config/js/cp.js"></script>
	<script type="text/javascript"
		src="${pageContext.request.contextPath}/mkp/gi/js/confirm-dialog.js"></script>
    <script type="text/javascript" src="${pageContext.request.contextPath}/mkp/gi/js/select.js"></script>
	<script>
        document.addEventListener('DOMContentLoaded', function() {
            addModalDialog("confSaveChange", "Confirmaci&oacute;n", "saveChange" );
            addSelectComponente("slct_estado");
            addSelectComponente("slct_pais");
            addSelectComponente("slct_tipo");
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