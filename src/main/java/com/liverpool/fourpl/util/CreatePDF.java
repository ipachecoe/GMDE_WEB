package com.liverpool.fourpl.util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.util.Base64;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.Utilities;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.liverpool.fourpl.action.BaseAction;
import com.liverpool.fourpl.beans.GuiaResponse;

public class CreatePDF extends BaseAction {
	
	private static final long serialVersionUID = 3400707005287142327L;
	
	public String createPdfAcuse(List<GuiaResponse> lstLP, List<GuiaResponse> lstC3, String context) throws IOException, DocumentException {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		float margin = Utilities.millimetersToPoints(12.7f);
		Document doc = new Document(PageSize.LETTER,margin,margin,margin,margin);
		PdfWriter.getInstance(doc, baos);
		doc.open();
		
		int partes = lstLP.size() / 58;
		if(lstLP.size() % 58>0) {
			partes++;
		}
		for(int i=1; i<=partes; i++){
			doc.add(createTablaAcuse(lstLP, lstC3, context, i, partes));
			doc.newPage();
		}
        doc.close();
        
		byte[] pdf = baos.toByteArray();
		byte[] encodedBytes = Base64.getEncoder().encode(pdf);
		String pdfInBase64 = new String(encodedBytes);
		return pdfInBase64;
	}
	
	public PdfPTable createHeaderAcuse(List<GuiaResponse> lstC3, String context) throws DocumentException, IOException {
		GuiaResponse gr = new GuiaResponse();
		for(GuiaResponse grX : lstC3) {
			gr = grX;
		}
		
		//Tamao letra
		BaseFont bf = BaseFont.createFont(context+"/fonts/calibri.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
		Font font = new Font(bf, 11.6f, Font.NORMAL);
		float lineSpacing = 21f;
	    
	    PdfPTable table = new PdfPTable(5);
	    
	    PdfPCell cell;
		//Header
		cell = new PdfPCell(new Phrase(lineSpacing, "FECHA CREACION:", font));
		cell.setBorder(Rectangle.NO_BORDER);
		table.addCell(cell);
		cell = new PdfPCell(new Phrase(lineSpacing, gr.getEtiqueta(), font));
		cell.setBorder(Rectangle.NO_BORDER);
		table.addCell(cell);
		cell = new PdfPCell(new Phrase(lineSpacing, " ", font));
		cell.setBorder(Rectangle.NO_BORDER);
		table.addCell(cell);
		cell = new PdfPCell(new Phrase(lineSpacing, "PROVEEDOR:", font));
		cell.setBorder(Rectangle.NO_BORDER);
		table.addCell(cell);
		cell = new PdfPCell(new Phrase(lineSpacing, gr.getPl3(), font));
		cell.setBorder(Rectangle.NO_BORDER);
		table.addCell(cell);
		
		cell = new PdfPCell(new Phrase(lineSpacing, "LOC ORIGEN:", font));
		cell.setBorder(Rectangle.NO_BORDER);
		table.addCell(cell);
		cell = new PdfPCell(new Phrase(lineSpacing, gr.getCentro(), font));
		cell.setBorder(Rectangle.NO_BORDER);
		table.addCell(cell);
		cell = new PdfPCell(new Phrase(lineSpacing, " ", font));
		cell.setBorder(Rectangle.NO_BORDER);
		table.addCell(cell);
		cell = new PdfPCell(new Phrase(lineSpacing, "FOLIO:", font));
		cell.setBorder(Rectangle.NO_BORDER);
		table.addCell(cell);
		cell = new PdfPCell(new Phrase(lineSpacing, gr.getGuiaID(), font));
		cell.setBorder(Rectangle.NO_BORDER);
		table.addCell(cell);
		
		return table;
	}
	
	public PdfPTable createTablaAcuse(List<GuiaResponse> lstLP, List<GuiaResponse> lstC3, String context, int parte, int partes) throws DocumentException, IOException {
		//Tamao letra
		BaseFont bf = BaseFont.createFont(context+"/fonts/calibri.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
		Font font = new Font(bf, 11.6f, Font.NORMAL);
		float lineSpacing = 21f;
		PdfPCell cell;
		//Parte que recorre
		int ini, fin;
		fin = parte * 58;
		ini = fin - 58;
		if(fin > lstLP.size()) {
			fin = lstLP.size();
		}
		
	    //Principal
	    PdfPTable mainTable = new PdfPTable(2);
	    mainTable.setWidthPercentage(100.0f);
	    //Header
	    cell = new PdfPCell(this.createHeaderAcuse(lstC3, context));
	    cell.setBorder(Rectangle.NO_BORDER);
	    cell.setColspan(2);
	    mainTable.addCell(cell);
	    //No de pagina
	    cell = new PdfPCell(new Phrase(lineSpacing, "PAGINA: " + parte + "/" + partes, font));
		cell.setBorder(Rectangle.NO_BORDER);
		cell.setColspan(2);
		mainTable.addCell(cell);
		//Separacion
	    cell = new PdfPCell(new Phrase(lineSpacing, " ", font));
		cell.setBorder(Rectangle.NO_BORDER);
		cell.setColspan(2);
		mainTable.addCell(cell);
	    
	    //Variables de tabla
		PdfPTable tLeft = new PdfPTable(3);
		tLeft.setTotalWidth(new float[]{ 210, 100, 100 });
		PdfPTable tRight = new PdfPTable(3);
		tRight.setTotalWidth(new float[]{ 210, 100, 100 });
		//Cabecero Izquierda
		cell = new PdfPCell(new Phrase(lineSpacing, "GUIA", font));
		cell.setBorder(Rectangle.NO_BORDER);
		cell.setFixedHeight(lineSpacing);
		tLeft.addCell(cell);
		cell = new PdfPCell(new Phrase(lineSpacing, "PQ", font));
		cell.setBorder(Rectangle.NO_BORDER);
		cell.setFixedHeight(lineSpacing);
		tLeft.addCell(cell);
		cell = new PdfPCell(new Phrase(lineSpacing, "LP", font));
		cell.setBorder(Rectangle.NO_BORDER);
		cell.setFixedHeight(lineSpacing);
		tLeft.addCell(cell);
		//Cabecero Derecha
		cell = new PdfPCell(new Phrase(lineSpacing, "GUIA", font));
		cell.setBorder(Rectangle.NO_BORDER);
		cell.setFixedHeight(lineSpacing);
		tRight.addCell(cell);
		cell = new PdfPCell(new Phrase(lineSpacing, "PQ", font));
		cell.setBorder(Rectangle.NO_BORDER);
		cell.setFixedHeight(lineSpacing);
		tRight.addCell(cell);
		cell = new PdfPCell(new Phrase(lineSpacing, "LP", font));
		cell.setBorder(Rectangle.NO_BORDER);
		cell.setFixedHeight(lineSpacing);
		tRight.addCell(cell);
		
		//Barre lista
		for(int i=ini; i<fin; i++){
			GuiaResponse comp = lstLP.get(i);
			if(i%2==0) {
				cell = new PdfPCell(new Phrase(lineSpacing, Utils.getNoNulo(comp.getGuiaID()), font));
				cell.setBorder(Rectangle.NO_BORDER);
				cell.setFixedHeight(lineSpacing);
				tLeft.addCell(cell);
				cell = new PdfPCell(new Phrase(lineSpacing, Utils.getNoNulo(comp.getRemision()), font));
				cell.setBorder(Rectangle.NO_BORDER);
				cell.setFixedHeight(lineSpacing);
				tLeft.addCell(cell);
				cell = new PdfPCell(new Phrase(lineSpacing, Utils.getNoNulo(comp.getLp()), font));
				cell.setBorder(Rectangle.NO_BORDER);
				cell.setFixedHeight(lineSpacing);
				tLeft.addCell(cell);
			}else {
				cell = new PdfPCell(new Phrase(lineSpacing, Utils.getNoNulo(comp.getGuiaID()), font));
				cell.setBorder(Rectangle.NO_BORDER);
				cell.setFixedHeight(lineSpacing);
				tRight.addCell(cell);
				cell = new PdfPCell(new Phrase(lineSpacing, Utils.getNoNulo(comp.getRemision()), font));
				cell.setBorder(Rectangle.NO_BORDER);
				cell.setFixedHeight(lineSpacing);
				tRight.addCell(cell);
				cell = new PdfPCell(new Phrase(lineSpacing, Utils.getNoNulo(comp.getLp()), font));
				cell.setBorder(Rectangle.NO_BORDER);
				cell.setFixedHeight(lineSpacing);
				tRight.addCell(cell);
			}
		}
		
		//une tabla izquierda
		cell = new PdfPCell(tLeft);
		cell.setBorder(Rectangle.NO_BORDER);
		mainTable.addCell(cell);
		//une tabla derecha
		cell = new PdfPCell(tRight);
		cell.setBorder(Rectangle.NO_BORDER);
		mainTable.addCell(cell);
		//une footer
		if(parte == partes) {
			cell = new PdfPCell(new Phrase(lineSpacing, " ", font));
			cell.setBorder(Rectangle.NO_BORDER);
			cell.setColspan(2);
			mainTable.addCell(cell);
			cell = new PdfPCell(this.createFooterAcuse(lstLP.size(), context));
			cell.setBorder(Rectangle.NO_BORDER);
			cell.setColspan(2);
			mainTable.addCell(cell);
		}
		return mainTable;
	}
	
	public PdfPTable createFooterAcuse(int noGuias, String context) throws DocumentException, IOException {
		//Tamao letra
		BaseFont bf = BaseFont.createFont(context+"/fonts/calibri.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
		Font font = new Font(bf, 11.6f, Font.NORMAL);
		float lineSpacing = 21f;
	    
	    PdfPTable table = new PdfPTable(2);
	    
	    PdfPCell cell;
		//Footer
		cell = new PdfPCell(new Phrase(lineSpacing, "TOTAL GUIAS: " + noGuias, font));
		cell.setBorder(Rectangle.NO_BORDER);
		cell.setColspan(2);
		table.addCell(cell);
		cell = new PdfPCell(new Phrase(lineSpacing, " ", font));
		cell.setBorder(Rectangle.NO_BORDER);
		cell.setColspan(2);
		table.addCell(cell);
		//
		cell = new PdfPCell(new Phrase(lineSpacing, "NOMBRE Y FIRMA DEL RECOLECTOR:", font));
		cell.setBorder(Rectangle.NO_BORDER);
		table.addCell(cell);
		cell = new PdfPCell(new Phrase(lineSpacing, "NOMBRE Y FIRMA DEL PERSONAL DE LIVERPOOL:", font));
		cell.setBorder(Rectangle.NO_BORDER);
		table.addCell(cell);
		cell = new PdfPCell(new Phrase(lineSpacing, " ", font));
		cell.setBorder(Rectangle.NO_BORDER);
		cell.setColspan(2);
		table.addCell(cell);
		cell = new PdfPCell(new Phrase(lineSpacing, " ", font));
		cell.setBorder(Rectangle.NO_BORDER);
		cell.setColspan(2);
		table.addCell(cell);
		//lineas
		cell = new PdfPCell(new Phrase(lineSpacing, "______________________________", font));
		cell.setBorder(Rectangle.NO_BORDER);
		table.addCell(cell);
		cell = new PdfPCell(new Phrase(lineSpacing, "_________________________________________", font));
		cell.setBorder(Rectangle.NO_BORDER);
		table.addCell(cell);
		
		return table;
	}
	
	public InputStream transformaArchivo(String archivo){
		InputStream inputStream = null;
	    File fileToDownload = new File(archivo);	    
        try {
			inputStream = new FileInputStream(fileToDownload);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
		return inputStream;
	}
	
	public String formatImporte(double importe) {
		String strMask = "$#,##0.00";
		DecimalFormat decimalFormat = new DecimalFormat(strMask);
		return decimalFormat.format(importe);
	}
}
