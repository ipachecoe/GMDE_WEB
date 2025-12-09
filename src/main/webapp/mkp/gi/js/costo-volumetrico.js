var inputsLoaded = {};

var page = 0;
var pageRecrods = 10;
var filterTriggerTimeOut;
var tableFilter;

var newRecors = 0;

document.addEventListener('DOMContentLoaded', function() {
    
    initializeInputListeners();
    setFiltersFromAction();
    
});

function removeNewRecord(row){
    var inputs = row.querySelectorAll('[id*="-iptTxt-costvol"], [id*="-iptCbx-costvol"]');
    for (const input of inputs) {
        delete  inputsLoaded[input.id];
    }
    row.remove();
    enableSaveButton();
}

function addNewRecord(row){
    let newRowNew = row.cloneNode(true);
    
    newRecors++;
    
    newRowNew.id=newRowNew.id.substring(0,newRowNew.id.lastIndexOf("-") + 1 ) + newRecors;
    
    let aRemoveRow = newRowNew.querySelectorAll('[id*="removeNewRow-"')[0];
    aRemoveRow.id = aRemoveRow.id.substring(0,aRemoveRow.id.lastIndexOf("-") + 1 ) + newRecors;
    aRemoveRow.style ="";
    
    let aAddRow = newRowNew.querySelectorAll('[id*="addNewRow-"')[0];
    aAddRow.id = aAddRow.id.substring(0,aAddRow.id.lastIndexOf("-") + 1 ) + newRecors;
    aAddRow.style.display ="none";
    
    let slcts = newRowNew.querySelectorAll('[id*="slct_"')
    if(!slcts) slcts = [];
    
    for(const slct of slcts){
        slct.id = slct.id.substring(0,slct.id.lastIndexOf("-") + 1 ) + newRecors;
    }
    
    let inputs = newRowNew.querySelectorAll('[id*="-iptTxt-costvol"], [id*="-iptCbx-costvol"]');
    
    for (const input of inputs) {
        input.addEventListener("input", validateInputChange);
        input.dataset.fila=input.dataset.fila.substring(0,input.dataset.fila.lastIndexOf("-") + 1) + newRecors;
        input.id=input.id.substring(0,input.id.lastIndexOf("-") + 1 ) + newRecors;
        input.value="";
        inputsLoaded[input.id] = { "orgValue": input.value, "changed": false, "empty": true, "recordId": input.dataset.fila, "changedValue": input.value };
    }
    
    row.insertAdjacentElement('afterend', newRowNew);
    
    for(const slct of slcts){
        addSelectComponente(slct.id);
    }
        
    enableSaveButton();
}

function initializeInputListeners(){
    var inputs = document.querySelectorAll('[id*="-iptTxt-costvol"], [id*="-iptCbx-costvol"]');
    for (const input of inputs) {
        if (!input.id.includes("nuevo") && !input.id.includes("iptCbx")) {
            inputsLoaded[input.id] = { "orgValue": input.value, "changed": false, "empty": false, "recordId": input.dataset.fila, "changedValue": input.value };
        } else {
            inputsLoaded[input.id] = { "orgValue": input.value, "changed": false, "empty": true, "recordId": input.dataset.fila, "changedValue": input.value };
        }
        input.addEventListener("input", validateInputChange);
    }
}

function setFiltersFromAction(){
    
    var inputJsonTableFilter = document.getElementById("jsonTableFilter")
    
    if(inputJsonTableFilter && inputJsonTableFilter.value){
        tableFilter = JSON.parse(inputJsonTableFilter.value);
        if(tableFilter.filters){
            for (let [key, value] of Object.entries(tableFilter.filters)) {
                document.getElementById("fltr_"+key).value = value
            }
            for(let icon of  document.getElementsByClassName("orderingIcon")){
                
                let ordig = tableFilter.ordering.find(o => o.includes(capitalizeStr(icon.id.substring(6))))
                
                if(!ordig){
                    if(!icon.classList.contains("orderingNone")){
                        icon.classList.remove("bi-arrow-up")
                        icon.classList.remove("bi-arrow-down")
                        icon.classList.add("orderingNone")
                    }
                    continue;
                }
                if(ordig.includes("DESC") && !icon.classList.contains("bi-arrow-down")){
                    icon.classList.remove("orderingNone")
                    icon.classList.remove("bi-arrow-up")
                    icon.classList.add("bi-arrow-down")
                    continue;
                }
                if(ordig.includes("ASC") && !icon.classList.contains("bi-arrow-up")){
                    icon.classList.remove("orderingNone")
                    icon.classList.remove("bi-arrow-down")
                    icon.classList.add("bi-arrow-up")
                    continue;
                }
            }
        }
        if(tableFilter.records){
            document.getElementById("rowsSelected").value = tableFilter.records
            pageRecrods = tableFilter.records;
        }
        page = tableFilter.offset / pageRecrods; 
    }
    document.getElementById("navPage").innerHTML = page;
}

function nextPage(){
    var rows = document.getElementsByClassName("livTable-record");
    if(!rows || rows.length <= 0){
        return;
    }
    page++;
    loadRecords(false, false);
}

function beforePage(){
    if(page <= 0){  
        page = 0;
        return;
    }
    page--;
    loadRecords(false, false);
}

function swtichOrdering(ordigId){
    let icon = document.getElementById("ordig_" + ordigId);
    if(icon.classList.contains("bi-arrow-up")){
        icon.classList.remove("bi-arrow-up");
        icon.classList.add("orderingNone");
    }else if(icon.classList.contains("bi-arrow-down")){
        icon.classList.remove("bi-arrow-down");
        icon.classList.add("bi-arrow-up");
    }else{
        icon.classList.remove("orderingNone");
        icon.classList.add("bi-arrow-down");
    }
    loadRecords(true, true);
}

function loadRecords(resetPage, waitForMoreInput){
    clearTimeout(filterTriggerTimeOut);
    var inputsFilter = document.querySelectorAll('[id^="fltr_"]');
    var input;
    if(resetPage){
        page = 0;
    }
    pageRecrods = document.getElementById("rowsSelected").value;
    tableFilter = {"records" : pageRecrods, "offset" : pageRecrods * page, "filters" : {}, "ordering" : []}
    
    for (i = 0; i < inputsFilter.length; i++) {
        
        input = inputsFilter[i];
    
        if(input.value){
            tableFilter["filters"][input.name] = input.value;
        }
    }
    
    var iconsOrdig = document.querySelectorAll('[id^="ordig_"]');
    
    for(io of iconsOrdig){
        if(io.classList.contains("bi-arrow-up")){
            tableFilter["ordering"].push(capitalizeStr(io.id.substring(6)) + "-ASC");
            continue;
        }
        if(io.classList.contains("bi-arrow-down")){
            tableFilter["ordering"].push(capitalizeStr(io.id.substring(6)) + "-DESC");
            continue;
        }
    }
    
    var jsonTableFilter = document.getElementById("jsonTableFilter");
    jsonTableFilter.value = JSON.stringify(tableFilter);
    
    filterTriggerTimeOut = setTimeout(function(){
        showLiverpoolLoader();
            document.getElementById('frm-gi').action = 'gi-loadCostosVolumetricos.action';
            document.getElementById('frm-gi').submit();
    },waitForMoreInput ? 800 : 0);
}

function enableSaveButton() {

    let strActiveNewRecord = document.getElementById("btn-new").ariaExpanded;
    var isNewRecordActive = /^true$/i.test(strActiveNewRecord);
    var showSaveButton = false;
    var isThereEmptyField = false;
    var isThereEmptyNewRecord = false;
    var isThereChanges=false;

    if (isNewRecordActive) {
        document.getElementById("btn-new-icon").classList.remove("bi-plus-lg");
        document.getElementById("btn-new-icon").classList.add("bi-chevron-compact-up");
        document.querySelectorAll('[id^="tr-nuevo-"]').forEach(rn => rn.classList.add("livTable-newRow"));
    } else {
        document.getElementById("btn-new-icon").classList.add("bi-plus-lg");
        document.getElementById("btn-new-icon").classList.remove("bi-chevron-compact-up");
        document.querySelectorAll('[id^="tr-nuevo-"]').forEach(rn => rn.classList.remove("livTable-newRow"));
    }

    for (const [id, input] of Object.entries(inputsLoaded)) {
        if (id.includes("nuevo") && isNewRecordActive && input["empty"]) {
            isThereEmptyNewRecord=true;
            break;
        }
        
        if (!id.includes("nuevo") && input["empty"]) {
            isThereEmptyField = true;
            break;
        }
        if (!id.includes("nuevo") && input["changed"]) {
            isThereChanges = true;
        }
    }
    
    if(isNewRecordActive){
        if(!isThereEmptyNewRecord && !isThereEmptyField){
            showSaveButton = true;
        }
    }else{
        if(!isThereEmptyField && isThereChanges){
            showSaveButton = true;
        }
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

    let local = inputsLoaded['local-iptTxt-costvol-'+rowId];
    let foraneo = inputsLoaded['foraneo-iptTxt-costvol-'+rowId];
    
    if(!inputId.includes("nuevo")){
        if (local["orgValue"] != local["changedValue"] || foraneo["orgValue"] != foraneo["changedValue"]){
            domTr?.classList?.add("livTable-rowEdited");
        }else {
            domTr?.classList?.remove("livTable-rowEdited");
        }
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
            if (!nivServChanged[input["recordId"]]) {
                nivServChanged[input["recordId"]] = {};
            }
            nivServChanged[input["recordId"]][tipo] = input["changedValue"];
        }
    }

    document.getElementById("hdn-changes").value = JSON.stringify(nivServChanged);
    document.getElementById('frm-gi').action = 'gi-saveCostoVolumetricoChanges.action';
    document.getElementById('frm-gi').submit();
}

function saveDelete() {
    showLiverpoolLoader();
    var nivServChanged = {};
    
    let recordId = document.getElementById("hdn-deleteSelected").value.split("-");
    
    nivServChanged['delete'] = {};
    nivServChanged['delete']['min'] = recordId[0].trim();
    nivServChanged['delete']['max'] = recordId[1].trim();
    nivServChanged['delete']['_3pl'] = recordId[2].trim();

    document.getElementById("hdn-changes").value = JSON.stringify(nivServChanged);
    document.getElementById('frm-gi').action = 'gi-saveCostoVolumetricoDelete.action';
    document.getElementById('frm-gi').submit();
}

function selectDelete(e){
    document.getElementById("hdn-deleteSelected").value = e.delegateTarget.id;
}

function saveListaCostos() {
    showLiverpoolLoader();
    document.getElementById('frm-gi').action = "gi-saveCostos.action";
    document.getElementById('frm-gi').enctype = "multipart/form-data";
    document.getElementById('frm-gi').submit();
}

function onchageFile(input){
    if(input.files && input.files.length > 0){
        if (!document.getElementById("btn-saveListaCostos").classList.contains("livShow")) {
            document.getElementById("btn-saveListaCostos").removeAttribute('disabled');
            document.getElementById("btn-saveListaCostos").classList.add("livShow");
        }
    }else{
        if (document.getElementById("btn-saveListaCostos").classList.contains("livShow")) {
            document.getElementById("btn-saveListaCostos").setAttribute('disabled', 'disabled');
            document.getElementById("btn-saveListaCostos").classList.remove("livShow");
        }
    }
}