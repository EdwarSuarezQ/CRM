package com.crm.controller;

import com.crm.dto.ClienteReporte;
import com.crm.dto.OportunidadReporte;
import com.crm.dto.VentaReporte;
import com.crm.mapper.ReporteMapper;
import com.crm.service.ReporteService;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRParameter;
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
import org.springframework.web.bind.annotation.RequestParam;
import com.crm.util.FechaUtils;

@Controller
@RequestMapping("/reportes/pdf")
public class ReportePdfController {

  @Autowired
  private ReporteService reporteService;

  @Autowired
  private ReporteMapper reporteMapper;

  private final Map<String, JasperReport> reportes = new HashMap<>();

  private JasperReport compilar(String archivo) throws JRException, java.io.IOException {
    JasperReport reporte = reportes.get(archivo);
    if (reporte != null) {
      return reporte;
    }
    synchronized (reportes) {
      reporte = reportes.get(archivo);
      if (reporte != null) {
        return reporte;
      }
      try (InputStream jrxml = new ClassPathResource("informes/" + archivo).getInputStream()) {
        reporte = JasperCompileManager.compileReport(jrxml);
      }
      reportes.put(archivo, reporte);
      return reporte;
    }
  }

  private HashMap<String, Object> parametros(String titulo) {
    HashMap<String, Object> params = new HashMap<>();
    params.put("ReportTitle", titulo);
    params.put("FechaReporte", LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
    params.put(JRParameter.REPORT_LOCALE, new Locale("es", "CO"));
    return params;
  }

  @GetMapping("/ventas")
  public ResponseEntity<byte[]> reporteVentasPdf() throws JRException, java.io.IOException {
    List<VentaReporte> datos = reporteService.datosVentasReporte();
    JasperPrint impresion = JasperFillManager.fillReport(compilar("ventas.jrxml"),
        parametros("Reporte de Ventas - CRM-UniPacífico"),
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
    JasperPrint impresion = JasperFillManager.fillReport(compilar("ventas.jrxml"),
        parametros("Reporte de Ventas - CRM-UniPacífico"),
        new JRBeanCollectionDataSource(datos));
    return exportarExcel(impresion, "reporte_ventas.xlsx");
  }

  @GetMapping("/oportunidades")
  public ResponseEntity<byte[]> reporteOportunidadesPdf(
      @RequestParam(required = false) Long vendedorId,
      @RequestParam(required = false) String estado,
      @RequestParam(required = false) String fechaInicio,
      @RequestParam(required = false) String fechaFin) throws JRException, java.io.IOException {
    LocalDate inicio = FechaUtils.parsear(fechaInicio);
    LocalDate fin = FechaUtils.parsear(fechaFin);
    List<OportunidadReporte> datos = reporteService.datosOportunidades(vendedorId, estado, inicio, fin);
    JasperPrint impresion = JasperFillManager.fillReport(compilar("oportunidades.jrxml"),
        parametros("Reporte de Oportunidades - CRM-UniPacífico"),
        new JRBeanCollectionDataSource(datos));
    byte[] pdf = JasperExportManager.exportReportToPdf(impresion);
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte_oportunidades.pdf")
        .contentType(MediaType.APPLICATION_PDF)
        .body(pdf);
  }

  @GetMapping("/oportunidades/excel")
  public ResponseEntity<byte[]> reporteOportunidadesExcel(
      @RequestParam(required = false) Long vendedorId,
      @RequestParam(required = false) String estado,
      @RequestParam(required = false) String fechaInicio,
      @RequestParam(required = false) String fechaFin) throws JRException, java.io.IOException {
    LocalDate inicio = FechaUtils.parsear(fechaInicio);
    LocalDate fin = FechaUtils.parsear(fechaFin);
    List<OportunidadReporte> datos = reporteService.datosOportunidades(vendedorId, estado, inicio, fin);
    JasperPrint impresion = JasperFillManager.fillReport(compilar("oportunidades.jrxml"),
        parametros("Reporte de Oportunidades - CRM-UniPacífico"),
        new JRBeanCollectionDataSource(datos));
    return exportarExcel(impresion, "reporte_oportunidades.xlsx");
  }

  @GetMapping("/clientes")
  public ResponseEntity<byte[]> reporteClientesPdf() throws JRException, java.io.IOException {
    List<ClienteReporte> datos = reporteService.datosClientes();
    JasperPrint impresion = JasperFillManager.fillReport(compilar("clientes.jrxml"),
        parametros("Reporte de Clientes - CRM-UniPacífico"),
        new JRBeanCollectionDataSource(datos));
    byte[] pdf = JasperExportManager.exportReportToPdf(impresion);
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte_clientes.pdf")
        .contentType(MediaType.APPLICATION_PDF)
        .body(pdf);
  }

  @GetMapping("/clientes/excel")
  public ResponseEntity<byte[]> reporteClientesExcel() throws JRException, java.io.IOException {
    List<ClienteReporte> datos = reporteService.datosClientes();
    JasperPrint impresion = JasperFillManager.fillReport(compilar("clientes.jrxml"),
        parametros("Reporte de Clientes - CRM-UniPacífico"),
        new JRBeanCollectionDataSource(datos));
    return exportarExcel(impresion, "reporte_clientes.xlsx");
  }

  @GetMapping("/vendedor")
  public ResponseEntity<byte[]> reporteVendedorPdf(@RequestParam Long vendedorId,
      @RequestParam(required = false) String fechaInicio,
      @RequestParam(required = false) String fechaFin) throws JRException, java.io.IOException {
    LocalDate inicio = FechaUtils.parsear(fechaInicio);
    LocalDate fin = FechaUtils.parsear(fechaFin);
    ReporteService.ResumenVendedor resumen = reporteService.resumenVendedor(vendedorId, inicio, fin);
    List<OportunidadReporte> datos = resumen.oportunidades().stream()
        .map(reporteMapper::toOportunidadDto).toList();
    HashMap<String, Object> params = parametros("Reporte por Vendedor - CRM-UniPacífico");
    params.put("VendedorNombre", resumen.vendedor() != null ? resumen.vendedor().getNombre() : "N/A");
    params.put("TotalVentas", "$" + resumen.totalVentas().toString());
    params.put("TotalClientes", String.valueOf(resumen.clientes().size()));
    params.put("TotalOportunidades", String.valueOf(resumen.oportunidades().size()));
    JasperPrint impresion = JasperFillManager.fillReport(compilar("vendedor.jrxml"),
        params, new JRBeanCollectionDataSource(datos));
    byte[] pdf = JasperExportManager.exportReportToPdf(impresion);
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte_vendedor.pdf")
        .contentType(MediaType.APPLICATION_PDF)
        .body(pdf);
  }

  @GetMapping("/vendedor/excel")
  public ResponseEntity<byte[]> reporteVendedorExcel(@RequestParam Long vendedorId,
      @RequestParam(required = false) String fechaInicio,
      @RequestParam(required = false) String fechaFin) throws JRException, java.io.IOException {
    LocalDate inicio = FechaUtils.parsear(fechaInicio);
    LocalDate fin = FechaUtils.parsear(fechaFin);
    ReporteService.ResumenVendedor resumen = reporteService.resumenVendedor(vendedorId, inicio, fin);
    List<OportunidadReporte> datos = resumen.oportunidades().stream()
        .map(reporteMapper::toOportunidadDto).toList();
    HashMap<String, Object> params = parametros("Reporte por Vendedor - CRM-UniPacífico");
    params.put("VendedorNombre", resumen.vendedor() != null ? resumen.vendedor().getNombre() : "N/A");
    params.put("TotalVentas", "$" + resumen.totalVentas().toString());
    params.put("TotalClientes", String.valueOf(resumen.clientes().size()));
    params.put("TotalOportunidades", String.valueOf(resumen.oportunidades().size()));
    JasperPrint impresion = JasperFillManager.fillReport(compilar("vendedor.jrxml"),
        params, new JRBeanCollectionDataSource(datos));
    return exportarExcel(impresion, "reporte_vendedor.xlsx");
  }

  private ResponseEntity<byte[]> exportarExcel(JasperPrint impresion, String nombreArchivo)
      throws JRException {
    JRXlsxExporter exporter = new JRXlsxExporter();
    exporter.setExporterInput(new SimpleExporterInput(impresion));
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(out));
    exporter.exportReport();
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + nombreArchivo)
        .contentType(MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .body(out.toByteArray());
  }
}
