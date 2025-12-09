<%@ taglib prefix="s" uri="/struts-tags"%>
<%@taglib  uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<body>
    <div class="offcanvas offcanvas-start livMenu-body" tabindex="-1" id="mkp-liver-menu" aria-labelledby="liverpoolCanvasLabel">
        <div class="offcanvas-header livMenu-header">
            <a href="${pageContext.request.contextPath}/" class="livMenu-headerIcon">
                <img src="${pageContext.request.contextPath}/mkp/img/mkp-icon.svg" />
            </a>
            <button type="button" class="btn-close livMenu-headerBtnClose" data-bs-dismiss="offcanvas" aria-label="Close"></button>
        </div>
        <hr />
        <div class="offcanvas-body">
            <nav class="livMenu-nav">
                <div class="livMenu-list">
                
                    <s:iterator value="#attr.SESION_MENU_DB" var="menu" status="rowStatus">
                    
                        <div class="livMenu-group">
                            <div class="livMenu-groupTitle" role="button" data-bs-toggle="collapse" data-bs-target="#ul-sb-${rowStatus.index}" aria-expanded="false" aria-controls="ul-sb-${rowStatus.index}">
                                <i class="bi bi-dot"></i>
                                <a>
                                    ${menu.title}
                                    <c:if test="${menu.getIcon() != null && !menu.getIcon().isEmpty()}">
                                        <i class="bi ${menu.getIcon()}"></i>
                                    </c:if>
                                </a>
                            </div>
                            <div id="ul-sb-${rowStatus.index}" class="collapse livMenu-groupLinks">
                                <s:iterator value="%{#menu.subMenus}" var="subMenu" status="rowStatusSB">
                                    <s:url var="sbUrl%{rowStatus.index}%{rowStatusSB.index}" action="%{#subMenu.action}" namespace="%{#subMenu.namespace}" >
                                        <s:param name="currentJspPage">${subMenu.getJspPage()}</s:param>
                                        <s:param name="actionName">${subMenu.getAction()}</s:param>
                                        <s:param name="strNavigation">${subMenu.getStrNavigation()}</s:param>
                                    </s:url>
                                    <s:a href="%{sbUrl}%{rowStatus.index}%{rowStatusSB.index}" onclick="showLiverpoolLoader();" >
                                        <div class="livMenu-groupLink">
                                            ${subMenu.getTitle()}
                                            <c:if test="${subMenu.getIcon() != null && !subMenu.getIcon().isEmpty()}">
                                                <i class="bi ${subMenu.getIcon()}"></i>
                                            </c:if>
                                        </div>
                                    </s:a>
                                </s:iterator>
                            </div>
                        </div>
                    </s:iterator>
                </div>
            </nav>
        </div>
    </div>
</body>