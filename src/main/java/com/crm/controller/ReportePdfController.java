package com.crm.controller;

import com.crm.dto.VentaReporte;
import com.crm.service.ReporteService;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/reportes/pdf")
public class ReportePdfController {

  @Autowired
  private ReporteService reporteService;

  private JasperReport compilarReporte() throws JRException, java.io.IOException {
    InputStream jrxml = new ClassPathResource("informes/ventas.jrxml").getInputStream();
    return JasperCompileManager.compileReport(jrxml);
  }

  private HashMap<String, Object> parametros() {
    HashMap<String, Object> params = new HashMap<>();
    params.put("ReportTitle", "Reporte de Ventas - CRM");
    params.put("FechaReporte", LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
    return params;
  }

  @GetMapping("/ventas")
  public ResponseEntity<byte[]> reporteVentasPdf() throws JRException, java.io.IOException {
    List<VentaReporte> datos = reporteService.datosVentasReporte();
    JasperPrint impresion = JasperFillManager.fillReport(compilarReporte(), parametros(),
        new JRBeanCollectionDataSource(datos));
    byte[] pdf = JasperExportManager.exportReportToPdf(impresion);
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte_ventas.pdf")
        .contentType(MediaType.APPLICATION_PDF)
        .body(pdf);
  }

  @GetMapping("/ventas/excel")
  public ResponseEntity<byte[]> reporteVentasExcel() throws JRException, java.io.IOException {
    List<VentaReporte> datos = reporteService.datosVentasReporte();
    JasperPrint impresion = JasperFillManager.fillReport(compilarReporte(), parametros(),
        new JRBeanCollectionDataSource(datos));

    JRXlsxExporter exporter = new JRXlsxExporter();
    exporter.setExporterInput(new SimpleExporterInput(impresion));
    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(out));
    exporter.exportReport();

    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte_ventas.xlsx")
        .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .body(out.toByteArray());
  }
}
