var inputsLoaded = {};

function sortTable(e) {
    var table, rows, switching, i, shouldSwitch, inptRow;
    table = document.getElementById("nivServTable");
    inptRow = e.target.id.substring()
    switching = true;
    /* Make a loop that will continue until
    no switching has been done: */
    while (switching) {
        // Start by saying: no switching is done:
        switching = false;
        rows = table.rows;
        /* Loop through all table rows (except the
        first, which contains table headers): */
        for (i = 2; i < (rows.length - 1); i++) {
            // Start by saying there should be no switching:
            shouldSwitch = false;
            /* Get the two elements you want to compare,
            one from current row and one from the next: */
            pun1 = rows[i].querySelector('[id^="iptTxt-nivserv-puntaje-"]');
            est1 = rows[i].querySelector('[id^="iptCkb-nivserv-estatus-"]');
            
            pun2 = rows[i+1].querySelector('[id^="iptTxt-nivserv-puntaje-"]');
            est2 = rows[i+1].querySelector('[id^="iptCkb-nivserv-estatus-"]');
            // Check if the two rows should switch place:
            if ((est1.checked == false && est2.checked == true) 
                || (parseFloat(pun1.value) < parseFloat(pun2.value) && est2.checked == true))  {
                // If so, mark as a switch and break the loop:
                shouldSwitch = true;
                break;
            }
        }
        if (shouldSwitch) {
            /* If a switch has been marked, make the switch
            and mark that a switch has been done: */
            rows[i].parentNode.insertBefore(rows[i + 1], rows[i]);
            switching = true;
        }
        
        for (i = 2; i < (rows.length - 1); i++) {
            var ranking = rows[i].querySelector('[id^="td-nivserv-ranking-"]');
            ranking.innerHTML =  i - 1;
        }
    }
}

function enableSaveButton() {

    let strActiveNewRecord = document.getElementById("btn-new").ariaExpanded;
    var isNewRecordActive = /^true$/i.test(strActiveNewRecord);
    var showSaveButton = false;
    var isThereEmptyField = false;

    if (isNewRecordActive) {
        document.getElementById("btn-new-icon").classList.remove("bi-plus-lg");
        document.getElementById("btn-new-icon").classList.add("bi-chevron-compact-up");
        document.getElementById("tr-newRecord").classList.add("livTable-newRow");
    } else {
        document.getElementById("btn-new-icon").classList.add("bi-plus-lg");
        document.getElementById("btn-new-icon").classList.remove("bi-chevron-compact-up");
        document.getElementById("tr-newRecord").classList.remove("livTable-newRow");
    }

    for (const [id, input] of Object.entries(inputsLoaded)) {
        if (id.includes("nuevo") && isNewRecordActive && input["empty"]) {
            showSaveButton = false;
            break;
        }
        if (!id.includes("nuevo") && input["empty"]) {
            showSaveButton = false;
            isThereEmptyField = true;
            break;
        }
        if (!id.includes("nuevo") && input["changed"]) {
            showSaveButton = true;
        }
    }

    if (isNewRecordActive && !isThereEmptyField
        && inputsLoaded['iptCkb-nivserv-estatus-nuevo']['changed']
        && inputsLoaded['iptCbx-nivserv-3pl-nuevo']['changed']
        && inputsLoaded['iptTxt-nivserv-puntaje-nuevo']['changed']) {
        showSaveButton = true;
    }


    if (showSaveButton) {
        if (!document.getElementById("btn-save").classList.contains("livShow")) {
            document.getElementById("btn-save").removeAttribute('disabled');
            document.getElementById("btn-save").classList.add("livShow");
        }
    } else {
        if (document.getElementById("btn-save").classList.contains("livShow")) {
            document.getElementById("btn-save").setAttribute('disabled', 'disabled');
            document.getElementById("btn-save").classList.remove("livShow");
        }
    }
}

var validateInputChange = function(e) {
    let inputId = e.target.id;
    let rowId = inputId.substring(inputId.lastIndexOf('-') + 1, inputId.length)
    let domTr = document.getElementById("tr-" + rowId);
    
    inputsLoaded[e.target.id]["changedValue"] = e.target.value;

    if (inputsLoaded[e.target.id]["orgValue"] != e.target.value) {
        inputsLoaded[e.target.id]["changed"] = true;
    } else {
        inputsLoaded[e.target.id]["changed"] = false;
    }

    if (e.target.value != '') {
        inputsLoaded[e.target.id]["empty"] = false;
    } else {
        inputsLoaded[e.target.id]["empty"] = true;
    }
    
    let pun = inputsLoaded['iptTxt-nivserv-puntaje-'+rowId];
    let est = inputsLoaded['iptCkb-nivserv-estatus-'+rowId];
        
    if(pun["orgValue"] != pun["changedValue"] || est["orgValue"] != est["changedValue"]){
        domTr?.classList?.add("livTable-rowEdited");
    }else{
        domTr?.classList?.remove("livTable-rowEdited");
    }
    enableSaveButton();
}

function saveChanges() {
    showLiverpoolLoader();
    var nivServChanged = {};

    let strActiveNewRecord = document.getElementById("btn-new").ariaExpanded;
    var isNewRecordActive = /^true$/i.test(strActiveNewRecord);

    for (const [id, input] of Object.entries(inputsLoaded)) {
        if (input["changed"] && (isNewRecordActive || !id.includes("nuevo"))) {
            var tipo = id.substring(0, id.indexOf('-'));
            if (!nivServChanged[input["plId"]]) {
                nivServChanged[input["plId"]] = {};
            }
            nivServChanged[input["plId"]][tipo] = input["changedValue"];
        }
    }

    document.getElementById("hdn-changes").value = JSON.stringify(nivServChanged);
    document.getElementById('frm-gi').action = 'gi-saveNivelesDeServicioChanges.action';
    document.getElementById('frm-gi').submit();
}

document.addEventListener('DOMContentLoaded', function() {
    var inputs = document.querySelectorAll('[id^="ipt"]');
    for (const input of inputs) {
        if (!input.id.includes("nuevo")) {
            inputsLoaded[input.id] = { "orgValue": input.value, "changed": false, "empty": false, "plId": input.alt, "changedValue": input.value };
        } else {
            inputsLoaded[input.id] = { "orgValue": input.value, "changed": false, "empty": true, "plId": 'nuevo', "changedValue": input.value };
        }
        input.addEventListener("input", validateInputChange);
        input.addEventListener("input", sortTable);
    }

    document.getElementById("iptCkb-nivserv-estatus-nuevo").click();
    document.getElementById("iptCkb-nivserv-estatus-nuevo").disabled = true;
});