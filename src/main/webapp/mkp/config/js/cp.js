var page = 0;
var pageRecrods = 10;
var filterTriggerTimeOut;
var tableFilter;

document.addEventListener('DOMContentLoaded', function() {
    
    setFiltersFromAction();
    
});

function selectDelete(e){
    document.getElementById("hdn-selected").value = e.currentTarget.id;
}

function saveDelete() {
    showLiverpoolLoader();
    var viewChanges = {};
    
    let recordId = document.getElementById("hdn-selected").value;
    
    viewChanges['delete'] = {};
    viewChanges['delete']['cpID'] = recordId.trim();

    document.getElementById("hdn-changes").value = JSON.stringify(viewChanges);
    document.getElementById('frm-mkp').action = 'conf-deleteCP.action';
    document.getElementById('frm-mkp').submit();
}

function saveListaCPs() {
    showLiverpoolLoader();
    document.getElementById('frm-mkp').action = "conf-saveCPFile.action";
    document.getElementById('frm-mkp').enctype = "multipart/form-data";
    document.getElementById('frm-mkp').submit();
}

function goToReturn() {
    showLiverpoolLoader();
    document.getElementById('frm-mkp').action = 'conf-redirectCPList.action';
    document.getElementById('frm-mkp').submit();
}

function goToEdit(e) {
    
    showLiverpoolLoader();
    var viewChanges = {};
    
    let recordId = e.currentTarget.id;
    
    viewChanges['edit'] = {};
    viewChanges['edit']['cpID'] = recordId.trim();

    document.getElementById("hdn-changes").value = JSON.stringify(viewChanges);
    
    document.getElementById('frm-mkp').action = 'conf-redirectCPEdit.action';
    document.getElementById('frm-mkp').submit();
}

function goToCreate() {
    
    showLiverpoolLoader();
    
    document.getElementById('frm-mkp').action = 'conf-redirectCPCrete.action';
    document.getElementById('frm-mkp').submit();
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
        if(tableFilter.records && document.getElementById("rowsSelected")){
            document.getElementById("rowsSelected").value = tableFilter.records
            pageRecrods = tableFilter.records;
        }
        page = tableFilter.offset / pageRecrods; 
    }
    
    if(document.getElementById("navPage")){
        document.getElementById("navPage").innerHTML = page;
    } 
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
            document.getElementById('frm-mkp').action = 'conf-loadCPs.action';
            document.getElementById('frm-mkp').submit();
    },waitForMoreInput ? 800 : 0);
}

function saveChange() {
    showLiverpoolLoader();

    document.getElementById('frm-mkp').action = 'conf-saveChange.action';
    document.getElementById('frm-mkp').submit();
}

function onchageFile(input){
    if(input.files && input.files.length > 0){
        if (!document.getElementById("btn-saveListaCps").classList.contains("livShow")) {
            document.getElementById("btn-saveListaCps").removeAttribute('disabled');
            document.getElementById("btn-saveListaCps").classList.add("livShow");
        }
    }else{
        if (document.getElementById("btn-saveListaCps").classList.contains("livShow")) {
            document.getElementById("btn-saveListaCps").setAttribute('disabled', 'disabled');
            document.getElementById("btn-saveListaCps").classList.remove("livShow");
        }
    }
}
