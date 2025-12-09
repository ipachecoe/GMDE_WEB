// Privilegios que cambiaron al presionar un checkbox ALL
var privilegesChanged = {};

/**
 * Evento del select para seleccionar el Perfil
 */
function selectPrivilegio() {
    showLoader();
    privilegesChanged = {};
    document.getElementById('config').action = 'config-selectPrivilegio.action';
    document.getElementById('config').submit();
}

/**
 * Evento del boton Guaurdar
 */

function savePrivilegios() {
    var modifyPriv = {};
    var originalPriv = JSON.parse(document.getElementById('originalPriv').value);
    var allCkbs = document.querySelectorAll('.ckbPriv');
    for(var idx = 0; idx < allCkbs.length; idx++){
        
        var modFun = allCkbs.item(idx).id.split('-_-');
        var priv = undefined;
        
        priv = originalPriv[modFun[2]].find(f => f.funcionOper === modFun[1] && f.funcionModulo === modFun[0])
        
        if(!priv ){
            console.log(allCkbs.item(idx).name);
        }
        
        if(priv.onOff !=  allCkbs.item(idx).checked){
            modifyPriv[priv.funcionModulo+'-_-'+priv.funcionOper] = allCkbs.item(idx).checked;
        }
    }
    console.log(modifyPriv);
    document.getElementById('_jsonPrivilegiosModificados').value = JSON.stringify(modifyPriv);
    document.getElementById('config').action = 'config-savePrivilegios.action';
    document.getElementById('config').submit();
}

/**
 * Prende todos los checkbox ALL de los privilegios, esto sucede cuando se 
 * preciona el checkbox Seleccionar Todo
 */
function uploadAll() {
    var ckbs = document.querySelectorAll('input[id*="ALL"]');
    for (var idx = 0; idx < ckbs.length; idx++) {
        var modFun = ckbs.item(idx).id.split('-_-');
        ckbs.item(idx).checked = document.getElementById('_all').checked;
        if(document.getElementById('_all').checked){
            ckbPrivilegioClick(modFun[0], modFun[2], 'ALL', ckbs.item(idx));
        }
    }
}

/**
 * Apaga el checkbox de ALL, esto sucede cuando se selecciona 
 * cualquier checkbox que no sea ALL 
 */
function eventNoCkbAll(modulo, moduloDesc) {
    if(!modulo.includes('Otros Privilegios')){
        document.getElementById(modulo + '-_-ALL-_-'+moduloDesc).checked = false;
        document.getElementById(modulo + '-_-HIDE-MODULE-_-'+moduloDesc).checked = false;
    }
}

/**
 * Apaga todos los checkbox del modulo excepto el checkbox de ALL, 
 * esto sucede cuando se presiona el checkbox ALL  
 */
function eventCkbAll(modulo, moduloDesc, ckbAll) {
    var ckbs = document.getElementsByName(moduloDesc);
    var privTurnOff = []; 
    if(moduloDesc.includes('Otros Privilegios') && 
        moduloDesc.includes('Paqueteria') && 
        moduloDesc.includes('Indicadores') && 
        !ckbAll.id.includes('HIDE-MODULE')){
        return;
    }
    if(ckbAll.checked){
        for (var idx = 0; idx < ckbs.length; idx++) {
            if ((!ckbs.item(idx).id.includes('ALL') || ckbAll.id.includes('HIDE-MODULE')) && 
                (!ckbs.item(idx).id.includes('HIDE-MODULE') || ckbAll.id.includes('ALL')) ) {
                if(ckbs.item(idx).checked){
                    privTurnOff.push(ckbs.item(idx).id);
                }
                ckbs.item(idx).checked = false;
            }
        }
        privilegesChanged[ckbAll.id] = privTurnOff;
    }else{
        if(privilegesChanged[ckbAll.id]){
            privTurnOff = privilegesChanged[ckbAll.id];
        }
        for(var idx = 0; idx < privTurnOff.length; idx++){
            document.getElementById(privTurnOff[idx]).checked = true;
        }
    }
}

/**
 * Evento click de cualquier checkbox de privilegios
 */
function ckbPrivilegioClick(modulo, moduloDesc, operacion, ckb) {
    if ('ALL' == operacion || 'HIDE-MODULE' == operacion) {
        eventCkbAll(modulo, moduloDesc, ckb);
    } else {
        eventNoCkbAll(modulo, moduloDesc);
    }
}

