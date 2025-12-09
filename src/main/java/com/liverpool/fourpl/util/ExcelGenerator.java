package com.liverpool.fourpl.util;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;

import com.opensymphony.xwork2.inject.Container;


public class ExcelGenerator {
	// Excel work book
			private HSSFWorkbook workbook;
		 
			// Fonts
			private HSSFFont headerFont;
			private HSSFFont contentFont;
		 
			// Styles
			private HSSFCellStyle headerStyle;
			private HSSFCellStyle oddRowStyle;
			private HSSFCellStyle evenRowStyle;
		 
			// Integer to store the index of the next row
			private int rowIndex;
	
	public HSSFWorkbook generateExcel(List<List<String>> list,  List<String> titulo , String nombreEtiqueta, boolean tiempo) {
		rowIndex = 0;
		workbook = new HSSFWorkbook();
		headerFont  = createFont(HSSFColor.WHITE.index, (short)12, true);
		contentFont = createFont(HSSFColor.BLACK.index, (short)10, false);
		
		
		headerStyle  = createStyle(headerFont,  HSSFCellStyle.ALIGN_CENTER, HSSFColor.PINK.index, true, HSSFColor.WHITE.index);
		oddRowStyle  = createStyle(contentFont, HSSFCellStyle.ALIGN_LEFT,   HSSFColor.GREY_25_PERCENT.index, true, HSSFColor.GREY_80_PERCENT.index);
		evenRowStyle = createStyle(contentFont, HSSFCellStyle.ALIGN_LEFT,   HSSFColor.WHITE.index, true, HSSFColor.GREY_80_PERCENT.index);
		HSSFSheet sheet = workbook.createSheet(nombreEtiqueta);	
	       List<String> encabezado = new ArrayList<String>();
	       encabezado = titulo;
		HSSFRow      headerRow    = sheet.createRow( rowIndex++ );					
		HSSFCell headerCell = null;
		for (int i = 0; i < encabezado.size(); i++) {
			headerCell = headerRow.createCell(i);
			headerCell.setCellStyle(headerStyle);
			headerCell.setCellValue( encabezado.get(i) );
		}

/*---------------Contenido---------*/
		HSSFRow  contentRow  = null;
		HSSFCell contentCell = null;		
		int num = 0;
		for (List<String> rowValues : list) {
			 
			// At each row creation, rowIndex must grow one unit
			contentRow = sheet.createRow( rowIndex++ );
			for (int i = 0; i < rowValues.size(); i++) {
				contentCell = contentRow.createCell(i);
				contentCell.setCellValue( rowValues.get(i) );
				
				if (tiempo == true) {
					if (rowValues.get(0).contains("-") ) {				
						
						contentCell.setCellStyle( num  == 1 ? oddRowStyle : evenRowStyle );
						
					}else {
						 num = 0;
						contentCell.setCellStyle( num  == 0 ? oddRowStyle : evenRowStyle );			
						
					}
					
				}else {
					
					// Style depends on if row is odd or even
					contentCell.setCellStyle( rowIndex % 2 == 0 ? oddRowStyle : evenRowStyle );
					
				}	
				
			}
		}
 
 
		// Autosize columns
		for (int i = 0; i < encabezado.size(); sheet.autoSizeColumn(i++));
     
    
								
		
		
		 for (int i = 0; i < list.size(); sheet.autoSizeColumn(i++));
//		 
			return workbook;
		}

	

	private HSSFFont createFont(short fontColor, short fontHeight, boolean fontBold) {
		 
		HSSFFont font = workbook.createFont();
	//	font.setBold(fontBold);
		font.setColor(fontColor);
		font.setFontName("Arial");
		font.setFontHeightInPoints(fontHeight);
 
		return font;
	}
	
	private HSSFCellStyle createStyle(HSSFFont font, short cellAlign, short cellColor, boolean cellBorder, short cellBorderColor) {
		 
		HSSFCellStyle style = workbook.createCellStyle();
		style.setFont(font);
		style.setAlignment(cellAlign);
		style.setFillForegroundColor(cellColor);
		style.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND);
 
		if (cellBorder) {
			style.setBorderTop(HSSFCellStyle.BORDER_THIN);
			style.setBorderLeft(HSSFCellStyle.BORDER_THIN);
			style.setBorderRight(HSSFCellStyle.BORDER_THIN);
			style.setBorderBottom(HSSFCellStyle.BORDER_THIN);
 
			style.setTopBorderColor(cellBorderColor);
			style.setLeftBorderColor(cellBorderColor);
			style.setRightBorderColor(cellBorderColor);
			style.setBottomBorderColor(cellBorderColor);
		}
 
		return style;
	}
	
	
	public HSSFWorkbook getWorkbook() {
		return workbook;
	}

	public void setWorkbook(HSSFWorkbook workbook) {
		this.workbook = workbook;
	}

	public HSSFFont getHeaderFont() {
		return headerFont;
	}

	public void setHeaderFont(HSSFFont headerFont) {
		this.headerFont = headerFont;
	}

	public HSSFFont getContentFont() {
		return contentFont;
	}

	public void setContentFont(HSSFFont contentFont) {
		this.contentFont = contentFont;
	}

	public HSSFCellStyle getHeaderStyle() {
		return headerStyle;
	}

	public void setHeaderStyle(HSSFCellStyle headerStyle) {
		this.headerStyle = headerStyle;
	}

	public HSSFCellStyle getOddRowStyle() {
		return oddRowStyle;
	}

	public void setOddRowStyle(HSSFCellStyle oddRowStyle) {
		this.oddRowStyle = oddRowStyle;
	}

	public HSSFCellStyle getEvenRowStyle() {
		return evenRowStyle;
	}

	public void setEvenRowStyle(HSSFCellStyle evenRowStyle) {
		this.evenRowStyle = evenRowStyle;
	}

	public int getRowIndex() {
		return rowIndex;
	}

	public void setRowIndex(int rowIndex) {
		this.rowIndex = rowIndex;
	}
	
		 

}
