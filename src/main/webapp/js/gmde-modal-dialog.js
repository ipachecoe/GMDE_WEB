function addModalDialog(idModal, title) {
	var domModal = document.getElementById(idModal);
	domModal.style.display = 'none';
	
	var dialogOK = 
	`<div class="md-behind" id="md-${idModal}" style="display:none" >
		<div class="md-container">
			<div class="md-container-close">
				<img 	src="${getContextPath()}/img/close.png" 
						style="width: 1.5em; cursor:pointer;" 
						title="Cerrar" 
						alt="Cerrar" 
						onclick="hideDialogOK('${idModal}')">
			</div>
			<div class="md-container-header">
				${title}
			</div>
			<hr />
			<div class="md-container-body">
				${domModal.innerHTML}
			</div>
			<hr />
			<div class="md-container-buttons">
				<div class="rps-boton">
					<button class="botonRosaM" id="btn_md_close" type="button" onclick="hideDialogOK('${idModal}')">OK</button>
				</div>
			</div>
		<div>
	</div>`
	;
	document.body.insertAdjacentHTML( 'afterbegin', dialogOK );
}

function hideDialogOK(idModal){
	var domModal = document.getElementById('md-' + idModal);
	domModal.style.display = 'none'
}

function showDialogOK(idModal) {
	var domModal = document.getElementById('md-' + idModal);
	domModal.style.display = 'flex'
}

function getContextPath() {
   return window.location.pathname.substring(0, window.location.pathname.indexOf("/",2));
}