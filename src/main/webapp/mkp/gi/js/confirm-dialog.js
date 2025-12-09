function addModalDialog(idModal, title, fnAction) {
    var domModal = document.getElementById(idModal);
    domModal.style.display = 'none';
    
    var dialogConfirm = `
    <div class="modal fade" id="mdl-${idModal}" data-bs-backdrop="static" data-bs-keyboard="false" tabindex="-1" aria-labelledby="mdl-${idModal}" aria-hidden="true">
      <div class="modal-dialog modal-dialog-centered ${Array.from(domModal.classList).join(' ')}">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title" id="staticBackdropLabel">
              ${title}
            </h5>
            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
          </div>
          <div class="modal-body">
            ${domModal.innerHTML}
          </div>
          <div class="modal-footer livModal-buttons">
            <button type="button" class="btn btn-Liv2" data-bs-dismiss="modal">Cancelar</button>
            <button type="button" class="btn btn-Liv" onclick="${fnAction}();">S&iacute;</button>
          </div>
        </div>
      </div>
    </div>
    `;
    document.body.insertAdjacentHTML('afterbegin', dialogConfirm );
    document.getElementById(idModal).remove();
}

function addModalDialogConfirm(idModal, title) {
    var domModal = document.getElementById(idModal);
    domModal.style.display = 'none';
    
    var dialogConfirm = `
    <div class="modal fade" id="mdl-${idModal}" data-bs-backdrop="static" data-bs-keyboard="false" tabindex="-1" aria-labelledby="mdl-${idModal}" aria-hidden="true">
      <div class="modal-dialog modal-dialog-centered ${Array.from(domModal.classList).join(' ')}">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title" id="staticBackdropLabel">
              ${title}
            </h5>
            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
          </div>
          <div class="modal-body">
            ${domModal.innerHTML}
          </div>
          <div class="modal-footer livModal-buttons">
            <button type="button" class="btn btn-Liv" data-bs-dismiss="modal">Aceptar</button>
          </div>
        </div>
      </div>
    </div>
    `;
    document.body.insertAdjacentHTML('afterbegin', dialogConfirm );
    document.getElementById(idModal).remove();
}