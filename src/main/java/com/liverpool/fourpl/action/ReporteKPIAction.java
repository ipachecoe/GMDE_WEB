package com.liverpool.fourpl.action;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.lang.reflect.Type;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletOutputStream;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.springframework.beans.factory.annotation.Autowired;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.liverpool.fourpl.beans.Empresa;
import com.liverpool.fourpl.beans.ResponseJSon;
import com.liverpool.fourpl.beans._3PL;
import com.liverpool.fourpl.beans.reportes.ReporteCostoDtl;
import com.liverpool.fourpl.beans.reportes.ReporteKPIResponse;
import com.liverpool.fourpl.service.CentrosService;
import com.liverpool.fourpl.service.ReportesService;
import com.liverpool.fourpl.service.UtilService;
import com.liverpool.fourpl.util.Constantes;
import com.liverpool.fourpl.util.Utils;

public class ReporteKPIAction extends BaseAction{

	@Autowired
	private CentrosService centrosService;
	@Autowired
	private ReportesService reportesService;
	@Autowired
	com.liverpool.fourpl.service._3PLService _3PLService;
	@Autowired
	UtilService utilService;
	
	private String strIdEmpresa;
	private String strMes;
	private String strAnio;
	private String strFechaModif;
	
	public String getStrIdEmpresa() {
		return strIdEmpresa;
	}
	public void setStrIdEmpresa(String strIdEmpresa) {
		this.strIdEmpresa = strIdEmpresa;
	}
	public String getStrMes() {
		return strMes;
	}
	public void setStrMes(String strMes) {
		this.strMes = strMes;
	}
	public String getStrAnio() {
		return strAnio;
	}
	public void setStrAnio(String strAnio) {
		this.strAnio = strAnio;
	}
	public String getStrFechaModif() {
		return strFechaModif;
	}
	public void setStrFechaModif(String strFechaModif) {
		this.strFechaModif = strFechaModif;
	}
	
	public String initReporteKPI() {
	
		clearFieldErrors();
		httpServletRequest.getSession().setAttribute("SESION_LIST_EMPRESAS",null);
		httpServletRequest.getSession().setAttribute("SESION_LIST_ANIOS",null);
		httpServletRequest.getSession().setAttribute("SESION_LIST_KPI",null);
		if(isValidSession()) {
			
			List<String> listAnios = new ArrayList<String>();
			SimpleDateFormat sdfYear = new SimpleDateFormat("yyyy");
			SimpleDateFormat sdfMonth = new SimpleDateFormat("MM");
			int intYear = 2019;
			strAnio = sdfYear.format(Calendar.getInstance().getTime());
			strMes = sdfMonth.format(Calendar.getInstance().getTime());
			int intYearAct = Integer.parseInt(strAnio);
			while(intYear <= intYearAct) {
				listAnios.add(String.valueOf(intYear));
				intYear++;
			}
			httpServletRequest.getSession().setAttribute("SESION_LIST_ANIOS",listAnios);
			
			ResponseJSon responseJSon = centrosService.requesteEmpresa(getStrEndPoint(Constantes.PARAMETER_ENDPOINT_CENTRO) + Constantes.ENDPOINT_EMPRESA + "/getAll" , getStrToken());
			if(responseJSon.getCode().equals("OK")) {
				Type listType = new TypeToken<ArrayList<Empresa>>() {}.getType();
				List<Empresa> listEmp =  (List<Empresa>) Utils.castJsonToObjectList(responseJSon.getData(), listType);
				httpServletRequest.getSession().setAttribute("SESION_LIST_EMPRESAS",listEmp);
			}
			
		}else {
			return "login";
		}
		return "costos2";
	}
	
	public String getReporteKPI() {
		clearFieldErrors();
		httpServletRequest.getSession().setAttribute("SESION_LIST_KPI",null);
		if(isValidSession()) {			
			if(strIdEmpresa == null || strIdEmpresa.isEmpty()) {
				addFieldError("err_empresaID", "Campo Empresa Obligatorio");
				return "costos2";
			}
			if(strAnio == null || strAnio.isEmpty()) {
				addFieldError("err_anio", "Campo A\u00f1o Obligatorio");
				return "costos2";
			}
			if(strMes == null || strMes.isEmpty()) {
				addFieldError("err_mes", "Campo Mes Obligatorio");
				return "costos2";
			}
			String strEndPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_REPORTES) + Constantes.ENDPOINT_REPORTES + "/getReporteKPI";
			ResponseJSon responseJSon = reportesService.restReporteKPI(strIdEmpresa, strAnio, strMes, strEndPoint , getStrToken(), getSession().getUsuarioId());
			
			ReporteKPIResponse reporteKPIResponse = new ReporteKPIResponse();
			
			if(responseJSon.getCode().equals("OK")) {
				Gson gson = new Gson();
			    String jsonStr = new String();
			    ObjectMapper Obj = new ObjectMapper();
			    
			    Object obj = (Object) responseJSon.getData();
			    try {
					jsonStr = Obj.writeValueAsString(obj);
					reporteKPIResponse = gson.fromJson(jsonStr, ReporteKPIResponse.class);
					
					_3PL pl3 = new _3PL();
					pl3.setCentroEmpresa(strIdEmpresa);
					
					List<_3PL> list3pl = _3PLService.getAll_3pl(pl3, getStrToken(), getStrEndPoint(Constantes.PARAMETER_ENDPOINT_3PL) );
					List<Empresa> listEmp =  (List<Empresa>) httpServletRequest.getSession().getAttribute("SESION_LIST_EMPRESAS");
					
					Empresa empresaObj = listEmp.stream().filter(emp -> emp.getEmpresaId().equals(strIdEmpresa)).findAny().orElse(new Empresa());
					
					if(reporteKPIResponse != null) {
						if(reporteKPIResponse.getListDtl() != null && !reporteKPIResponse.getListDtl().isEmpty()) {
							for(ReporteCostoDtl reporteCostoDtl :reporteKPIResponse.getListDtl()) {
								_3PL _3pl = list3pl.stream().filter(prov -> prov.get_3PLID().equals(reporteCostoDtl.get_3plid())).findAny().orElse(null);
								if(_3pl != null) {
									reporteCostoDtl.setNombre3PL(_3pl.get_3PLNombre());
									reporteCostoDtl.setTipo3PL(_3pl.get_3PLTipo());
									reporteCostoDtl.setNombreEmpresa(empresaObj.getEmpresaNom());
								}else {
									reporteCostoDtl.setNombre3PL("");
									reporteCostoDtl.setTipo3PL("");
									reporteCostoDtl.setNombreEmpresa(empresaObj.getEmpresaNom());
								}
							}
							httpServletRequest.getSession().setAttribute("SESION_LIST_KPI",reporteKPIResponse.getListDtl());
						}
						if(reporteKPIResponse.getReporteCostoHdr().getEstatus() == null) {
							if(reporteKPIResponse.getListDtl().size() <= 0) {
								addFieldError("errors", "Empresa/Año/Mes aun no generado");
								return "costos2";
							}
						}
						
						if(reporteKPIResponse.getReporteCostoHdr() != null) {					
							if(reporteKPIResponse.getReporteCostoHdr().getEstatus() != null && !reporteKPIResponse.getReporteCostoHdr().getEstatus().equals("OK")) {
								addFieldError("errors", "Proceso de actualizaci\u00f3n/generac\u00f3n ejecutandose");
							}else {
								if(reporteKPIResponse.getReporteCostoHdr().getEstatus() != null && reporteKPIResponse.getReporteCostoHdr().getEstatus().equals("OK")
										&& (reporteKPIResponse.getListDtl() == null || reporteKPIResponse.getListDtl().isEmpty())){
									addFieldError("errors", "Reporte generado pero no se encontraron registros a procesar");
								}
							}
							strFechaModif = reporteKPIResponse.getReporteCostoHdr().getDateModif() != null ? reporteKPIResponse.getReporteCostoHdr().getDateModif():"";
						}
						
						
					}
				} catch (JsonProcessingException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}		    
			    			 
			}else {
				addFieldError("errors", responseJSon.getMessage());
			}						
			
		}else {
			return "login";
		}
		return "costos2";
	}
	
	public String updateReporteKPI() {
		clearFieldErrors();
		if(isValidSession()) {			
			if(strIdEmpresa == null || strIdEmpresa.isEmpty()) {
				addFieldError("err_empresaID", "Campo Empresa Obligatorio");
				return "costos2";
			}
			if(strAnio == null || strAnio.isEmpty()) {
				addFieldError("err_anio", "Campo A\u00f1o Obligatorio");
				return "costos2";
			}
			if(strMes == null || strMes.isEmpty()) {
				addFieldError("err_mes", "Campo Mes Obligatorio");
				return "costos2";
			}
			String strEndPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_REPORTES) + Constantes.ENDPOINT_REPORTES + "/processReporteKPI";
			ResponseJSon responseJSon = reportesService.restReporteKPI(strIdEmpresa, strAnio, strMes, strEndPoint , getStrToken(), getSession().getUsuarioId());
			if(responseJSon.getCode().equals("OK")) {
				addFieldError("ok", responseJSon.getMessage());
			}else {
				addFieldError("errors", responseJSon.getMessage());
			}
		}else {
			return "login";
		}
		return "costos2";
	}
	
	public String generaExcelKPIDrill() {
		clearFieldErrors();
		if(isValidSession()) {			
			if(strIdEmpresa == null || strIdEmpresa.isEmpty()) {
				addFieldError("err_empresaID", "Campo Empresa Obligatorio");
				return "costos2";
			}
			if(strAnio == null || strAnio.isEmpty()) {
				addFieldError("err_anio", "Campo A\u00f1o Obligatorio");
				return "costos2";
			}
			if(strMes == null || strMes.isEmpty()) {
				addFieldError("err_mes", "Campo Mes Obligatorio");
				return "costos2";
			}
			String strEndPoint = getStrEndPoint(Constantes.PARAMETER_ENDPOINT_REPORTES) + Constantes.ENDPOINT_REPORTES + "/getReporteKPIDrill";
			ResponseJSon responseJSon = reportesService.restReporteKPI(strIdEmpresa, strAnio, strMes, strEndPoint , getStrToken(), getSession().getUsuarioId());
			if(responseJSon.getCode().equals("OK")) {
				addFieldError("ok", responseJSon.getMessage());
			}else {
				addFieldError("errors", responseJSon.getMessage());
			}
		}else {
			return "login";
		}
		return "costos2";
	}
	
	public String exportaExcelKPI() {
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyMMddHHmmss"); 
		SimpleDateFormat sdfRep = new SimpleDateFormat("yyyyMMdd");
		SimpleDateFormat sdfRepExcel = new SimpleDateFormat("yyyy/MM/dd");
		
		List<ReporteCostoDtl> listDtl = (List<ReporteCostoDtl>) httpServletRequest.getSession().getAttribute("SESION_LIST_KPI");
		Map<String, String> mapParam = utilService.getParametros();
		
		ReporteCostoDtl reporteCostoDtlTmp = listDtl.get(0);
		Calendar calendarDate = Calendar.getInstance();
		String strFechaFile = sdf.format(calendarDate.getTime());
		try {
			calendarDate.setTime(sdfRep.parse(reporteCostoDtlTmp.getDate() +"01"));
			String strFechaIniExcel = sdfRepExcel.format(calendarDate.getTime());
			calendarDate.add(Calendar.MONTH, 1);
			calendarDate.add(Calendar.DAY_OF_YEAR, -1);
			String strFechaFinExcel = sdfRepExcel.format(calendarDate.getTime());
			
			String strPathTemp = mapParam.containsKey(Constantes.REPORTES_EXCEL_INPUT) ? mapParam.get(Constantes.REPORTES_EXCEL_INPUT) : "/Users/mrojas/Desktop/LiverpoolWS/4PL_Web/ReporteKPI.xls";
			
			HSSFWorkbook workbook = new HSSFWorkbook(new FileInputStream(strPathTemp));
						
			HSSFSheet sheet1 = workbook.getSheetAt(0);				
			workbook.setSheetName(0, reporteCostoDtlTmp.getNombreEmpresa());
	        HSSFRow row = sheet1.getRow(2);
	        HSSFCell cell = row.createCell(3);
	        cell.setCellValue(strFechaIniExcel);
	        
	        row = sheet1.getRow(3);
	        cell = row.createCell(3);
	        cell.setCellValue(strFechaFinExcel);
			
	        int indRow = 0;
	        double dEst01F = 0.0d, dEst02F = 0.0d, dEst03F = 0.0d, dEst04F = 0.0d, dEst05F = 0.0d,
				   dCrt01F = 0.0d, dCrt02F = 0.0d, dCrt03F = 0.0d, dCrt04F = 0.0d, dCrt05F = 0.0d,
				   dTot01F = 0.0d, dTot02F = 0.0d, dGNUF = 0.0d, dRetF = 0.0d, dEntF = 0.0d, dCostoF = 0.0d;
	        
	        for(ReporteCostoDtl reporteCostoDtl : listDtl) {
	        	row = sheet1.createRow(8 + indRow++);
				
				cell = row.createCell(1);
				switch (reporteCostoDtl.getTipo3PL()) {
				case "1":
					cell.setCellValue("Cross Docking");
					break;
				case "2":
					cell.setCellValue("Directa");
					break;
				default:
					cell.setCellValue("Tradicional");
					break;
				}
		        
		        cell = row.createCell(2);
		        cell.setCellValue(reporteCostoDtl.getNombre3PL());		        
		        
				cell = row.createCell(3);
		        cell.setCellValue(reporteCostoDtl.getEst01() + reporteCostoDtl.getEst02() + reporteCostoDtl.getEst03() 
		        + reporteCostoDtl.getEst04() + reporteCostoDtl.getEst05());
		        
		        dTot01F += reporteCostoDtl.getEst01() + reporteCostoDtl.getEst02() + reporteCostoDtl.getEst03() 
		        + reporteCostoDtl.getEst04() + reporteCostoDtl.getEst05();
		        
		        cell = row.createCell(4);
		        cell.setCellValue(reporteCostoDtl.getEst01());
		        dEst01F += reporteCostoDtl.getEst01();
		        cell = row.createCell(5);
		        cell.setCellValue(reporteCostoDtl.getEst02());
		        dEst02F += reporteCostoDtl.getEst02();
		        cell = row.createCell(6);
		        cell.setCellValue(reporteCostoDtl.getEst03());
		        dEst03F += reporteCostoDtl.getEst03();
		        cell = row.createCell(7);
		        cell.setCellValue(reporteCostoDtl.getEst04());
		        dEst04F += reporteCostoDtl.getEst04();
		        cell = row.createCell(8);
		        cell.setCellValue(reporteCostoDtl.getEst05());
		        dEst05F += reporteCostoDtl.getEst05();
		        
		        cell = row.createCell(9);
		        cell.setCellValue(reporteCostoDtl.getCrt01() + reporteCostoDtl.getCrt02() + reporteCostoDtl.getCrt03()
		        + reporteCostoDtl.getCrt04() + reporteCostoDtl.getCrt05());
		        dTot02F += reporteCostoDtl.getCrt01() + reporteCostoDtl.getCrt02() + reporteCostoDtl.getCrt03()
		        + reporteCostoDtl.getCrt04() + reporteCostoDtl.getCrt05();
		        
		        cell = row.createCell(10);
		        cell.setCellValue(reporteCostoDtl.getCrt01());
		        dCrt01F += reporteCostoDtl.getCrt01();
		        cell = row.createCell(11);
		        cell.setCellValue(reporteCostoDtl.getCrt02());
		        dCrt02F += reporteCostoDtl.getCrt02();
		        cell = row.createCell(12);
		        cell.setCellValue(reporteCostoDtl.getCrt03());
		        dCrt03F += reporteCostoDtl.getCrt03();
		        cell = row.createCell(13);
		        cell.setCellValue(reporteCostoDtl.getCrt04());
		        dCrt04F += reporteCostoDtl.getCrt04();
		        cell = row.createCell(14);
		        cell.setCellValue(reporteCostoDtl.getCrt05());
		        dCrt05F += reporteCostoDtl.getCrt05();
		        
		        cell = row.createCell(15);
		        cell.setCellValue(reporteCostoDtl.getGnu());
		        dGNUF += reporteCostoDtl.getGnu();
		        cell = row.createCell(16);
		        cell.setCellValue(reporteCostoDtl.getRetor());
		        dRetF += reporteCostoDtl.getRetor();
		        cell = row.createCell(17);
		        cell.setCellValue(reporteCostoDtl.getEntre());
		        dEntF += reporteCostoDtl.getEntre();
		        cell = row.createCell(18);
		        cell.setCellValue(reporteCostoDtl.getCosto());	
		        dCostoF += reporteCostoDtl.getCosto();
	        }
	        
	        HSSFRow rowTot = sheet1.getRow(7);
	        HSSFCell cellTot = rowTot.getCell(1);
	        
	        
	        row = sheet1.createRow(8 + indRow++);
	        HSSFCellStyle style = workbook.createCellStyle();
	        style.cloneStyleFrom(cellTot.getCellStyle());	                
	        HSSFFont font = workbook.createFont();
	        font.setColor(HSSFColor.WHITE.index);
	        font.setFontHeightInPoints((short)12);
	        font.setBoldweight((short)12);
	        style.setFont(font); 
	        
	        cell = row.createCell(2);
	        cell.setCellValue("TOTALES");
	        cell.setCellStyle(style);
	        
	        cell = row.createCell(3);
	        cell.setCellValue(dTot01F);
	        cell.setCellStyle(style);
	        cell = row.createCell(4);
	        cell.setCellValue(dEst01F);
	        cell.setCellStyle(style);
	        cell = row.createCell(5);
	        cell.setCellValue(dEst02F);
	        cell.setCellStyle(style);
	        cell = row.createCell(6);
	        cell.setCellValue(dEst03F);
	        cell.setCellStyle(style);
	        cell = row.createCell(7);
	        cell.setCellValue(dEst04F);
	        cell.setCellStyle(style);
	        cell = row.createCell(8);
	        cell.setCellValue(dEst05F);
	        cell.setCellStyle(style);
	        
	        cell = row.createCell(9);
	        cell.setCellValue(dTot02F);
	        cell.setCellStyle(style);
	        cell = row.createCell(10);
	        cell.setCellValue(dCrt01F);
	        cell.setCellStyle(style);
	        cell = row.createCell(11);
	        cell.setCellValue(dCrt02F);
	        cell.setCellStyle(style);
	        cell = row.createCell(12);
	        cell.setCellValue(dCrt03F);
	        cell.setCellStyle(style);
	        cell = row.createCell(13);
	        cell.setCellValue(dCrt04F);
	        cell.setCellStyle(style);
	        cell = row.createCell(14);
	        cell.setCellValue(dCrt05F);
	        cell.setCellStyle(style);
	        
	        cell = row.createCell(15);
	        cell.setCellValue(dGNUF);
	        cell.setCellStyle(style);
	        cell = row.createCell(16);
	        cell.setCellValue(dRetF);
	        cell.setCellStyle(style);
	        cell = row.createCell(17);
	        cell.setCellValue(dEntF);
	        cell.setCellStyle(style);
	        cell = row.createCell(18);
	        cell.setCellValue(dCostoF);
	        cell.setCellStyle(style);
	        
	        String fileName = "ReporteKPI"+ getSession().getUsuarioId() + "_" + strFechaFile + ".xls";
            httpServletResponse.setContentType("application/vnd.ms-excel");
            httpServletResponse.setHeader("Content-Disposition", "attachment; filename=" + fileName);
            ServletOutputStream fileOut = httpServletResponse.getOutputStream();
            workbook.write(fileOut);
            fileOut.close();
            fileOut.flush();
			
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}				
		
		return "costos2";
	}
}
