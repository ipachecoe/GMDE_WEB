<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%> <%@ taglib prefix="s" uri="/struts-tags" %>
<!DOCTYPE html>
<html lang="en">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Document</title>
    <script
      type="text/javascript"
      src="${pageContext.request.contextPath}/js/jquery-1.9.1.min.js"
    ></script>
    <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.0/dist/chart.umd.min.js"></script>
	<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-sRIl4kxILFvY47J16cr9ZwB07vP4J8+LH7qKQnuqkuIAvNWLzeN8tE5YBujZqJLB" crossorigin="anonymous">
    <style>
      /* --- Estilos propios para un layout limpio y responsive --- */
      :root {
        --gutter: 1rem;
        --card-radius: 8px;
        --muted: #6c757d;
      }

      body {
        background: #f7f8fb;
        color: #222;
        padding: 1rem;
      }

      .top-filters {
        gap: var(--gutter);
      }

      .panel-card {
        background: #fff;
        border-radius: var(--card-radius);
        box-shadow: 0 1px 2px rgba(20, 20, 30, 0.04);
        padding: 1rem;
        margin-bottom: 1rem;
      }

      .charts-grid {
        display: grid;
        grid-template-columns: 1fr;
        gap: 1rem;
      }

      @media (min-width: 1000px) {
        .charts-grid {
          grid-template-columns: 2fr 1fr;
        }
      }

      .small-metric {
        display: flex;
        flex-direction: column;
        justify-content: center;
        min-height: 64px;
      }

      .table-wrapper {
        overflow: auto;
        max-height: 420px;
      }

      /* simple pill toggle */
      .btn-toggle .btn {
        border-radius: 999px;
      }

      /* placeholder text for empty states */
      .empty-state {
        text-align: center;
        padding: 2rem;
        color: var(--muted);
      }

      /* accessibility focus outlines */
      .form-control:focus,
      .btn:focus {
        box-shadow: 0 0 0 3px rgba(13, 110, 253, 0.12) !important;
        outline: none;
      }
    </style>
    <script type="text/javascript">
      $(window).load(function () {
        $(".loader").fadeOut("slow");
        $("#newRequest").hide();
        $("#arribaNuevaConsulta").hide();
        $("#abajoDetalle").hide();
      });
	  
	  
	  let datos = JSON.parse('${SESION_GRAFICAS}');
	  
    </script>
  </head>
  <body>
    <div class="loader"></div>
    <%@include file="/jsp/menu.jsp"%>
    <div class="area">
      <div class="lt11grisD">
        <ul class="tituloDesktop">
          <li>4PL</li>
          <li></li>
          <li>&nbsp;&gt;&nbsp;</li>
          <li class="tituloDesktopRosa">KPIs</li>
        </ul>
      </div>
    </div>
    <main class="container">
      <!-- FILTROS -->
      <section class="panel-card mb-3">
        <s:form
          id="filtersForm"
          class="row g-2 top-filters align-items-end justify-content-center"
          action="kpis-getInfo"
          namespace="/KPIs"
          method="post"
          onsubmit="showLoader();"
        >
          <!-- Fecha inicio -->
          <div class="col-12 col-md-3">
            <label for="fechaI" class="form-label small text-secondary"
              >Fecha desde</label
            >
            <input
              id="fechaI"
              name="fechaI"
              type="date"
              class="form-control"
              required
            />
          </div>

          <!-- Fecha fin -->
          <div class="col-12 col-md-3">
            <label for="fechaF" class="form-label small text-secondary"
              >Fecha hasta</label
            >
            <input
              id="fechaF"
              name="fechaF"
              type="date"
              class="form-control"
              required
            />
          </div>
          <!-- Acciones -->
          <div class="col-12 text-center">
            <button class="botonRosaM">Aplicar</button>
          </div>
        </s:form>
      </section>

      <s:if test="#session.SESION_DATAKPIS != null">
        <section class="panel-card mb-3">
          <!-- Tipo de entrega -->
          <div class="row">
            <div class="col-8 col-md-4">
              <div class="row">
                <span class="small text-secondary">Período</span>
              </div>
              <div class="row justify-content-center">
                <div class="d-flex justify-content-start">
                  <div class="p-1">
                    <s:property value="#session.SESION_PERIODO" />
                  </div>
                </div>
              </div>
            </div>
            <!--<div class="col-12 col-md-4">
              <label for="tipoEntrega" class="form-label small text-secondary"
                >Tipo de entrega</label
              >
              <select id="tipoEntrega" class="form-select">
                <option value="">— Todos —</option>
                <option value="entrega_domicilio">HD0D</option>
                <option value="sucursal">HD1D</option>
                <option value="locker">HD0DR</option>
                <option value="locker">HD1DR</option>
                <option value="locker">HD0DS</option>
                <option value="locker">HD1DS</option>
              </select>
            </div>

            <div class="col-12 col-md-4">
              <label for="proveedor" class="form-label small text-secondary"
                >Empresa</label
              >

              <select id="proveedor" name="proveedor" class="form-select">
                <option value="">— Todos —</option>

                <s:iterator value="#session.SESION_EMPREZA" var="fila">
                  <option value="#fila[0]">
                    <s:property value="#fila[1]" />
                  </option>
                </s:iterator>
              </select>
            </div>-->
          </div>
        </section>

        <!-- METRICS + CHARTS -->
        <section class="row g-3 mb-3">
          <div class="col-12 col-md-3">
            <div class="panel-card">
              <div class="small-metric">
                <div
                  class="d-flex justify-content-between align-items-start mb-2"
                >
                  <div>
                    <div class="text-muted small">Total guías</div>
                    <div id="metricTotal" class="h4 mb-3">
                      <s:property value="#session.SESION_TOTALG" />
                    </div>
                    <div class="text-muted small">Total guías flash</div>
                    <div id="metricTotal" class="h4 mb-3">
                      <s:property value="#session.SESION_TOTALF" />
                    </div>
                    <div class="text-muted small">Total rechazos</div>
                    <div id="metricTotal" class="h6 mb-0 text-danger">
                      <s:property value="#session.SESION_TOTALR" />
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="col-12 col-md-9">
            <div class="panel-card">
              <!-- Chart principal: serie temporal -->
              <div class="row p-2">
                <div
                  class="col-12 col-md-6 border-end border-1 border-secondary text-center"
                >
                  <h2 class="h6 mb-3">Guías creadas por 3PL</h2>
                  <canvas
                    id="timeSeriesChart"
                    width="100%"
                    height="100"
                  ></canvas>
                </div>
                <div class="col-12 col-md-6 text-center">
                  <h2 class="h6 mb-3">Guías rechazadas por 3PL</h2>
                  <canvas id="chartCanvas" width="100%" height="100"></canvas>
                </div>
              </div>
            </div>
          </div>
        </section>

        <section class="panel-card">
          <div class="d-flex align-items-center justify-content-between mb-2">
            <h3 class="h6 mb-0">Detalle de creadas</h3>
            <div class="text-muted small">
              Resultados:
              <span id="resultCount"
                ><s:property value="#session.SESION_DATAKPIS.size()"
              /></span>
            </div>
          </div>

          <div class="table-wrapper mb-2">
            <table
              id="tableEntregas"
              class="table table-striped-columns table-hover"
            >
              <thead class="table-light sticky-top">
                <tr>
                  <th>Tipo envio</th>
                  <th>3PLID</th>
                  <th>Empresa</th>
                  <th>Total</th>
                </tr>
              </thead>
              <tbody>
                <s:iterator value="#session.SESION_DATAKPIS">
                  <tr>
                    <s:iterator>
                      <td><s:property /></td>
                    </s:iterator>
                  </tr>
                </s:iterator>
              </tbody>
            </table>
          </div>
        </section>

        <section class="panel-card">
          <div class="d-flex align-items-center justify-content-between mb-2">
            <h3 class="h6 mb-0">Detalle de rechazadas</h3>
            <div class="text-muted small">
              Resultados:
              <span id="resultCount"
                ><s:property value="#session.SESION_RECHAZOS.size()"
              /></span>
            </div>
          </div>

          <div class="table-wrapper mb-2">
            <table
              id="tableEntregas"
              class="table table-striped-columns table-hover"
            >
              <thead class="table-light sticky-top">
                <tr>
                  <th>3PLID</th>
                  <th>Empresa</th>
                  <th>Total</th>
                </tr>
              </thead>
              <tbody>
                <s:iterator value="#session.SESION_RECHAZOS">
                  <tr>
                    <s:iterator>
                      <td><s:property /></td>
                    </s:iterator>
                  </tr>
                </s:iterator>
              </tbody>
            </table>
          </div>
        </section>
      </s:if>
    </main>
    <script>
      const dateFrom = document.getElementById("fechaI");
      const dateTo = document.getElementById("fechaF");

      dateFrom.addEventListener("change", () => {
        const fromValue = new Date(dateFrom.value);

        if (!isNaN(fromValue)) {
          // Establecer la fecha mínima permitida en dateTo (no puede ser anterior a dateFrom)
          dateTo.min = dateFrom.value;

          // Calcular fecha máxima (1 año después)
          let maxDate = new Date(fromValue);
          maxDate.setMonth(maxDate.getMonth() + 1);

          // Convertir a formato YYYY-MM-DD
          dateTo.max = maxDate.toISOString().split("T")[0];

          // Limpiar valor si no cumple la regla
          if (
            dateTo.value &&
            (dateTo.value < dateTo.min || dateTo.value > dateTo.max)
          ) {
            dateTo.value = "";
          }
        }
      });
    </script>
    <script>
      let chart1 = null;
      let chart2 = null;
	  
	  function crearPieConfig(labels, data) {
	    return {
	      type: "pie",
	      data: {
	        labels,
	        datasets: [
	          {
	            label: "# de guías",
	            data,
	            borderWidth: 1,
	          },
	        ],
	      },
	      options: {
	        responsive: true,
	        plugins: {
	          legend: {
	            position: "bottom",
	          },
	        },
	      },
	    };
	  }
	  
      window.addEventListener("load", () => {
        // PieChartManager.create(canvas, initialData, { doughnut: true });

		console.log(datos);
		
        const ctx1 = document.getElementById("timeSeriesChart");
        const ctx2 = document.getElementById("chartCanvas");

		let labelsC = []
		let valoresC = []
		
		let labelsR = []
		let valoresR = []
		
		for (let key in datos) {
		    console.log("Key:", key, "Valor:", datos[key]);
			
			labelsC.push(key)
			labelsR.push(key)
			
			valoresC.push(datos[key]["credas"])
			valoresR.push(datos[key]["rechazadas"])
		}
		
		const dataC = crearPieConfig(labelsC, valoresC);
		const dataR = crearPieConfig(labelsR, valoresR);

        chart1 = new Chart(ctx1, dataC);
        chart2 = new Chart(ctx2, dataR);
      });

      window.addEventListener("resize", () => {
        chart1.resize();
        chart2.resize();
      });
    </script>

  </body>
</html>
