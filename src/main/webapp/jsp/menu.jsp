<%@ taglib prefix="s" uri="/struts-tags" %>
<!DOCTYPE html>
<html lang="es">
  <head>
    <meta charset="UTF-8" />
    <meta http-equiv="X-UA-Compatible" content="IE=edge" />
    <meta http-equiv="Expires" content="never" />
    <meta http-equiv="CACHE-CONTROL" content="Private" />
    <title>4PL Liverpool</title>
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/css/styles.css"
    />
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/css/basicos.css"
    />
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/css/movil.css"
      media="(max-device-width:767px)"
    />
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/css/desktop.css"
      media="(min-device-width:768px)"
    />
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/css/movilalert.css"
      media="(max-device-width:767px)"
    />
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/css/desktopalert.css"
      media="(min-device-width:768px)"
    />
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/css/fonts.css"
    />
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/css/index.CuhuGT6z.css"
    />

    <meta
      name="viewport"
      content="width=device-width, initial-scale=1.0,user-scalable=no"
    />

    <script
      type="text/javascript"
      src="${pageContext.request.contextPath}/js/util.js"
    ></script>

    <script
      type="text/javascript"
      src="${pageContext.request.contextPath}/js/index.CuhuGT6z.js"
    ></script>
    <!-- <script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"></script>-->

    <script type="text/javascript">
      document.addEventListener(
        "contextmenu",
        function (e) {
          e.preventDefault();
        },
        false
      );
      /* $(document).ready(function () {
		    $('body').bind('cut copy paste', function (e) {
		        e.preventDefault();
		    });	   
		}); */
      function idleGeoLoc(context) {
        var userObj = '<%= session.getAttribute("SESION_USUARIOID")%>';
        var perfilObj = '<%= session.getAttribute("SESION_PERFILID")%>';
        var trackingObj = '<%= session.getAttribute("SESION_TRACKING_URL")%>';

        idleFunGeoLoc(context, userObj, perfilObj, trackingObj);
      }
    </script>
  </head>
  <body
    onload="idleLogout('${pageContext.request.contextPath}');idleGeoLoc('${pageContext.request.contextPath}');"
  >
    <div class="header-custom">
      <header
        class="fixed top-0 left-0 w-full z-50 bg-white shadow-sm max-h-14"
      >
        <div
          class="px-4 sm:px-6 lg:px-8 h-14 flex items-center justify-between"
        >
          <div class="flex items-center gap-3">
            <!-- Botón hamburguesa (solo visible en móvil) -->
            <button
              id="menuBtn"
              class="p-2 rounded hover:bg-gray-100 focus:outline-none focus:ring-2 focus:ring-indigo-500"
              aria-label="Abrir menú lateral"
              aria-controls="sidebarDesktop"
              aria-expanded="false"
            >
              <!-- Ícono hamburguesa -->
              <svg
                id="iconHamb"
                xmlns="http://www.w3.org/2000/svg"
                class="h-6 w-6"
                fill="none"
                viewBox="0 0 24 24"
                stroke="currentColor"
                stroke-width="1.5"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  d="M3.75 6.75h16.5M3.75 12h16.5M3.75 17.25h16.5"
                ></path>
              </svg>

              <!-- Ícono cerrar -->
              <svg
                id="iconClose"
                xmlns="http://www.w3.org/2000/svg"
                class="h-6 w-6 hidden"
                fill="none"
                viewBox="0 0 24 24"
                stroke="currentColor"
                stroke-width="1.5"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  d="M6 18 18 6M6 6l12 12"
                ></path>
              </svg>
            </button>

            <!-- Logo o nombre -->
            <a
              href="/Web4PL/Login/login-validarUsuario.action"
              class="flex items-center"
            >
              <img
                src="../img/liverpool_logo.gif"
                alt="Logo claro"
                class="h-8 w-auto block"
              />
            </a>
          </div>
          <div class="flex items-center gap-4">
            <span>
              <s:property value="#session.SESION_USUARIO.usuarioNombre" />
            </span>
            <!-- Ícono de notificaciones -->
            <a
              class="relative p-2 rounded hover:bg-gray-100 focus:outline-none focus:ring-2 focus:ring-indigo-500"
              aria-label="Notificaciones"
              href="${pageContext.request.contextPath}/Alertas/alertas-initAlertas.action"
            >
              <!-- Campana -->
              <svg
                xmlns="http://www.w3.org/2000/svg"
                width="24"
                height="24"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                stroke-width="2"
                stroke-linecap="round"
                stroke-linejoin="round"
                class="icon icon-tabler icons-tabler-outline icon-tabler-bell"
              >
                <path stroke="none" d="M0 0h24v24H0z" fill="none"></path>
                <path
                  d="M10 5a2 2 0 1 1 4 0a7 7 0 0 1 4 6v3a4 4 0 0 0 2 3h-16a4 4 0 0 0 2 -3v-3a7 7 0 0 1 4 -6"
                ></path>
                <path d="M9 17v1a3 3 0 0 0 6 0v-1"></path>
              </svg>

              <!-- Contador rojo -->
              <span
                class="absolute -top-1 -right-1 inline-flex items-center justify-center h-4 w-4 text-xs font-bold text-white bg-red-600 rounded-full"
              >
                0
              </span>
            </a>

            <!-- Botón normal -->
            <a
              class="px-3 py-2 text-sm font-medium rounded hover:bg-gray-100 focus:outline-none focus:ring-2 focus:ring-indigo-500"
              href="${pageContext.request.contextPath}/Login/login-closeSession.action"
            >
              <svg
                xmlns="http://www.w3.org/2000/svg"
                width="24"
                height="24"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                stroke-width="2"
                stroke-linecap="round"
                stroke-linejoin="round"
                class="icon icon-tabler icons-tabler-outline icon-tabler-door-exit"
              >
                <path stroke="none" d="M0 0h24v24H0z" fill="none"></path>
                <path d="M13 12v.01"></path>
                <path d="M3 21h18"></path>
                <path d="M5 21v-16a2 2 0 0 1 2 -2h7.5m2.5 10.5v7.5"></path>
                <path d="M14 7h7m-3 -3l3 3l-3 3"></path>
              </svg>
            </a>
          </div>
        </div>
      </header>

      <div
        id="backdrop"
        class="fixed inset-0 bg-black/40 opacity-0 pointer-events-none transition-opacity z-40 md:hidden"
      ></div>

      <aside
        id="sidebarDesktop"
        class="fixed left-0 top-14 h-[calc(100vh-3.5rem)] w-72 z-50 bg-[#E10098] shadow-lg transform -translate-x-full transition-transform duration-300 ease-out overflow-y-auto will-change-transform"
      >
        <nav class="px-2 py-3 text-sm" aria-label="Sidebar">
          <ul class="space-y-1" id="navListDesktop">
            <s:iterator value="#session.SESION_NEW_MENU" var="menu">
            <s:if test="#menu.submenu">
              <li class="rounded">
                <!-- Botón que abre el submenu -->
                <button
                  class="w-full flex items-center justify-between gap-3 px-3 py-2 rounded hover:bg-gray-100 hover:text-gray-700 text-gray-300 text-base font-bold"
                  data-toggle="submenu"
                  aria-expanded="false"
                  aria-controls="sm-<s:property value="#menu.titulo"/>"
                >
                  <span class="flex items-center gap-3">
                    <!-- (opcional) icono -->
                    <svg
                      xmlns="http://www.w3.org/2000/svg"
                      width="24"
                      height="24"
                      viewBox="0 0 24 24"
                      fill="none"
                      stroke="currentColor"
                      stroke-width="2"
                      stroke-linecap="round"
                      stroke-linejoin="round"
                      class="icon icon-tabler icons-tabler-outline icon-tabler-baseline-density-small"
                    >
                      <path stroke="none" d="M0 0h24v24H0z" fill="none" />
                      <path d="M4 3h16" />
                      <path d="M4 9h16" />
                      <path d="M4 15h16" />
                      <path d="M4 21h16" />
                    </svg>
                    <s:property value="#menu.titulo" />
                  </span>

                  <!-- chevron -->
                  <svg
                    class="chev h-4 w-4 transition-transform duration-200"
                    viewBox="0 0 20 20"
                    fill="currentColor"
                  >
                    <path
                      fill-rule="evenodd"
                      d="M5.23 7.21a.75.75 0 011.06.02L10 10.17l3.71-2.94a.75.75 0 111.06 1.06l-4.24 3.36a.75.75 0 01-.94 0L5.21 8.29a.75.75 0 01.02-1.08z"
                      clip-rule="evenodd"
                    ></path>
                  </svg>
                </button>

                <!-- Panel del submenu -->
                <ul
				  id="sm-<s:property value="#menu.titulo"/>"
                  class="overflow-hidden max-h-0 transition-all duration-300 pl-10 pr-2"
                >
                  <s:iterator value="#menu.submenuCont" var="submenu">
                    <li>
                      <a
                        href="<s:property value="#submenu.url"/>"
                        class="block px-3 py-2 rounded hover:bg-gray-100 hover:text-gray-700 text-gray-300 text-base font-bold"
                        data-route
                        onclick="showLoader();"
                      >
                        <s:property value="#submenu.titulo" />
                      </a>
                    </li>
                  </s:iterator>
                </ul>
              </li>
            </s:if>
            <s:else>
              <li>
                <a
                  href="<s:property value="#menu.url"/>"
                  class="flex items-center gap-3 px-3 py-2 rounded hover:bg-gray-100 hover:text-gray-700 text-gray-300"
                  data-route
                  onclick="showLoader();"
                >
                  <span class="inline-block w-5 h-5">
                    <svg
                      xmlns="http://www.w3.org/2000/svg"
                      width="24"
                      height="24"
                      viewBox="0 0 24 24"
                      fill="none"
                      stroke="currentColor"
                      stroke-width="2"
                      stroke-linecap="round"
                      stroke-linejoin="round"
                      class="icon icon-tabler icons-tabler-outline icon-tabler-minus"
                    >
                      <path stroke="none" d="M0 0h24v24H0z" fill="none" />
                      <path d="M5 12l14 0" />
                    </svg>
                  </span>
                  <s:property value="#menu.titulo" />
                </a>
              </li>
            </s:else>
          </s:iterator>
          </ul>
        </nav>
      </aside>
      <aside
        id="sidebarMobile"
        class="fixed inset-y-0 left-0 w-72 bg-[#E10098] border-r shadow-sm z-50 transform -translate-x-full transition-transform duration-300 ease-in-out will-change-transform overflow-y-auto"
      >
        <nav class="px-2 py-3 text-sm" aria-label="Sidebar">
          <ul class="space-y-1" id="navListMobile">
            <!-- puedes duplicar el markup o clonar por JS (abajo te dejo clon) -->
          </ul>
        </nav>
      </aside>
	  <div class="pt-14"></div>
    </div>
  </body>
</html>
