package com.andesfresh.portal.controlador;

import com.andesfresh.portal.modelo.Empleado;
import com.andesfresh.portal.modelo.Producto;
import com.andesfresh.portal.servicio.EmpleadoService;
import com.andesfresh.portal.servicio.ProductoService;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Reportes corporativos: CSV, Excel (Apache POI) y PDF (JasperReports). */
@Controller
@RequestMapping("/reportes")
public class ReporteController {

    private static final MediaType TIPO_EXCEL =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    private static final String[] CABECERAS =
            {"ID", "Nombre", "Marca", "Categoría", "Precio", "Cantidad", "Valor"};

    private static final String[] CABECERAS_EMPLEADOS =
            {"ID", "Nombres", "Apellidos", "Fecha de Ingreso", "Sueldo", "Dirección", "Cargo"};

    private final ProductoService productoService;
    private final EmpleadoService empleadoService;

    public ReporteController(ProductoService productoService, EmpleadoService empleadoService) {
        this.productoService = productoService;
        this.empleadoService = empleadoService;
    }

    // ---------- CSV (BOM UTF-8 + separador ';' para que Excel respete tildes y columnas) ----------
    @GetMapping("/csv")
    public ResponseEntity<byte[]> csv() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.join(";", CABECERAS)).append("\r\n");
        for (Producto p : productoService.listarTodos()) {
            double precio = p.getPrecio() == null ? 0.0 : p.getPrecio();
            int cantidad = p.getCantidad() == null ? 0 : p.getCantidad();
            sb.append(p.getId()).append(';')
              .append(campoCsv(p.getNombre())).append(';')
              .append(campoCsv(p.getMarca())).append(';')
              .append(campoCsv(p.getCategoria())).append(';')
              .append(String.format(Locale.US, "%.2f", precio)).append(';')
              .append(cantidad).append(';')
              .append(String.format(Locale.US, "%.2f", precio * cantidad))
              .append("\r\n");
        }
        byte[] texto = sb.toString().getBytes(StandardCharsets.UTF_8);
        byte[] bom = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] contenido = new byte[bom.length + texto.length];
        System.arraycopy(bom, 0, contenido, 0, bom.length);
        System.arraycopy(texto, 0, contenido, bom.length, texto.length);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposicion("attachment", "productos.csv"))
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(contenido);
    }

    // ---------- Excel (Apache POI) ----------
    @GetMapping("/excel")
    public ResponseEntity<byte[]> excel() throws IOException {
        List<Producto> productos = productoService.listarTodos();

        try (XSSFWorkbook libro = new XSSFWorkbook();
             ByteArrayOutputStream salida = new ByteArrayOutputStream()) {

            XSSFSheet hoja = libro.createSheet("Productos");

            // Estilo de cabecera
            XSSFFont fuenteCabecera = libro.createFont();
            fuenteCabecera.setBold(true);
            fuenteCabecera.setColor(IndexedColors.WHITE.getIndex());
            CellStyle estiloCabecera = libro.createCellStyle();
            estiloCabecera.setFont(fuenteCabecera);
            estiloCabecera.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            estiloCabecera.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            estiloCabecera.setAlignment(HorizontalAlignment.CENTER);
            estiloCabecera.setBorderBottom(BorderStyle.THIN);

            // Estilos numéricos
            CellStyle estiloMoneda = libro.createCellStyle();
            estiloMoneda.setDataFormat(libro.createDataFormat().getFormat("#,##0.00"));

            XSSFFont fuenteNegrita = libro.createFont();
            fuenteNegrita.setBold(true);
            CellStyle estiloTotalTexto = libro.createCellStyle();
            estiloTotalTexto.setFont(fuenteNegrita);
            estiloTotalTexto.setAlignment(HorizontalAlignment.RIGHT);
            CellStyle estiloTotalValor = libro.createCellStyle();
            estiloTotalValor.setFont(fuenteNegrita);
            estiloTotalValor.setDataFormat(libro.createDataFormat().getFormat("#,##0.00"));

            // Fila 1: cabecera
            Row cabecera = hoja.createRow(0);
            for (int c = 0; c < CABECERAS.length; c++) {
                Cell celda = cabecera.createCell(c);
                celda.setCellValue(CABECERAS[c]);
                celda.setCellStyle(estiloCabecera);
            }

            // Filas de datos: la fila Excel n = índice + 1 (la cabecera es la fila 1)
            for (int i = 0; i < productos.size(); i++) {
                Producto p = productos.get(i);
                Row fila = hoja.createRow(i + 1);
                int n = fila.getRowNum() + 1;

                fila.createCell(0).setCellValue(p.getId() == null ? 0 : p.getId());
                fila.createCell(1).setCellValue(p.getNombre() == null ? "" : p.getNombre());
                fila.createCell(2).setCellValue(p.getMarca() == null ? "" : p.getMarca());
                fila.createCell(3).setCellValue(p.getCategoria() == null ? "" : p.getCategoria());

                Cell precio = fila.createCell(4);
                precio.setCellValue(p.getPrecio() == null ? 0.0 : p.getPrecio());
                precio.setCellStyle(estiloMoneda);

                fila.createCell(5).setCellValue(p.getCantidad() == null ? 0 : p.getCantidad());

                Cell valor = fila.createCell(6);
                valor.setCellFormula("E" + n + "*F" + n);
                valor.setCellStyle(estiloMoneda);
            }

            // Fila final: total con =SUM(G2:G{n})
            int indiceTotal = productos.size() + 1;
            Row filaTotal = hoja.createRow(indiceTotal);
            Cell etiqueta = filaTotal.createCell(5);
            etiqueta.setCellValue("TOTAL");
            etiqueta.setCellStyle(estiloTotalTexto);
            Cell total = filaTotal.createCell(6);
            if (productos.isEmpty()) {
                total.setCellValue(0); // sin datos no hay rango que sumar
            } else {
                total.setCellFormula("SUM(G2:G" + (productos.size() + 1) + ")");
            }
            total.setCellStyle(estiloTotalValor);

            // Guarda también el valor calculado (visores que no recalculan) y ajusta columnas
            libro.getCreationHelper().createFormulaEvaluator().evaluateAll();
            for (int c = 0; c < CABECERAS.length; c++) {
                hoja.autoSizeColumn(c);
            }

            libro.write(salida);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, disposicion("attachment", "productos.xlsx"))
                    .contentType(TIPO_EXCEL)
                    .body(salida.toByteArray());
        }
    }

    // ---------- Excel de planilla de empleados ----------
    @GetMapping("/empleados/excel")
    public ResponseEntity<byte[]> excelEmpleados() throws IOException {
        List<Empleado> empleados = empleadoService.listar();
        DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        try (XSSFWorkbook libro = new XSSFWorkbook();
             ByteArrayOutputStream salida = new ByteArrayOutputStream()) {

            XSSFSheet hoja = libro.createSheet("Empleados");

            XSSFFont fuenteCabecera = libro.createFont();
            fuenteCabecera.setBold(true);
            fuenteCabecera.setColor(IndexedColors.WHITE.getIndex());
            CellStyle estiloCabecera = libro.createCellStyle();
            estiloCabecera.setFont(fuenteCabecera);
            estiloCabecera.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            estiloCabecera.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            estiloCabecera.setAlignment(HorizontalAlignment.CENTER);
            estiloCabecera.setBorderBottom(BorderStyle.THIN);

            CellStyle estiloMoneda = libro.createCellStyle();
            estiloMoneda.setDataFormat(libro.createDataFormat().getFormat("#,##0.00"));

            CellStyle estiloFecha = libro.createCellStyle();
            estiloFecha.setAlignment(HorizontalAlignment.CENTER);

            XSSFFont fuenteNegrita = libro.createFont();
            fuenteNegrita.setBold(true);
            CellStyle estiloTotalTexto = libro.createCellStyle();
            estiloTotalTexto.setFont(fuenteNegrita);
            estiloTotalTexto.setAlignment(HorizontalAlignment.RIGHT);
            CellStyle estiloTotalValor = libro.createCellStyle();
            estiloTotalValor.setFont(fuenteNegrita);
            estiloTotalValor.setDataFormat(libro.createDataFormat().getFormat("#,##0.00"));

            Row cabecera = hoja.createRow(0);
            for (int c = 0; c < CABECERAS_EMPLEADOS.length; c++) {
                Cell celda = cabecera.createCell(c);
                celda.setCellValue(CABECERAS_EMPLEADOS[c]);
                celda.setCellStyle(estiloCabecera);
            }

            for (int i = 0; i < empleados.size(); i++) {
                Empleado e = empleados.get(i);
                Row fila = hoja.createRow(i + 1);

                fila.createCell(0).setCellValue(e.getId() == null ? 0 : e.getId());
                fila.createCell(1).setCellValue(e.getNombres() == null ? "" : e.getNombres());
                fila.createCell(2).setCellValue(e.getApellidos() == null ? "" : e.getApellidos());

                Cell fecha = fila.createCell(3);
                fecha.setCellValue(e.getFechaIngreso() == null ? "" : e.getFechaIngreso().format(formatoFecha));
                fecha.setCellStyle(estiloFecha);

                Cell sueldo = fila.createCell(4);
                sueldo.setCellValue(e.getSueldo() == null ? 0.0 : e.getSueldo());
                sueldo.setCellStyle(estiloMoneda);

                fila.createCell(5).setCellValue(e.getDireccion() == null ? "" : e.getDireccion());
                fila.createCell(6).setCellValue(e.getCargo() == null ? "" : e.getCargo());
            }

            // Fila final: TOTAL PLANILLA con =SUM(E2:E{n})
            Row filaTotal = hoja.createRow(empleados.size() + 1);
            Cell etiqueta = filaTotal.createCell(3);
            etiqueta.setCellValue("TOTAL PLANILLA");
            etiqueta.setCellStyle(estiloTotalTexto);
            Cell total = filaTotal.createCell(4);
            if (empleados.isEmpty()) {
                total.setCellValue(0);
            } else {
                total.setCellFormula("SUM(E2:E" + (empleados.size() + 1) + ")");
            }
            total.setCellStyle(estiloTotalValor);

            libro.getCreationHelper().createFormulaEvaluator().evaluateAll();
            for (int c = 0; c < CABECERAS_EMPLEADOS.length; c++) {
                hoja.autoSizeColumn(c);
            }

            libro.write(salida);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, disposicion("attachment", "empleados.xlsx"))
                    .contentType(TIPO_EXCEL)
                    .body(salida.toByteArray());
        }
    }

    // ---------- PDF (JasperReports) ----------
    @GetMapping("/pdf")
    public ResponseEntity<byte[]> pdf() throws IOException {
        try (InputStream plantilla = new ClassPathResource("reportes/productos.jrxml").getInputStream()) {
            JasperReport reporte = JasperCompileManager.compileReport(plantilla);

            Map<String, Object> parametros = new HashMap<>();
            parametros.put("titulo", "Reporte de Inventario de Productos");

            JasperPrint impresion = JasperFillManager.fillReport(
                    reporte, parametros, new JRBeanCollectionDataSource(productoService.listarTodos()));
            byte[] pdf = JasperExportManager.exportReportToPdf(impresion);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, disposicion("inline", "productos.pdf"))
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdf);
        } catch (JRException ex) {
            throw new IllegalStateException("No se pudo generar el reporte PDF", ex);
        }
    }

    // ---------- utilidades ----------
    private String disposicion(String tipo, String nombreArchivo) {
        ContentDisposition.Builder b = "inline".equals(tipo)
                ? ContentDisposition.inline() : ContentDisposition.attachment();
        return b.filename(nombreArchivo).build().toString();
    }

    /** Entrecomilla el campo si contiene ';', comillas o saltos de línea. */
    private String campoCsv(String valor) {
        if (valor == null) {
            return "";
        }
        if (valor.contains(";") || valor.contains("\"") || valor.contains("\n") || valor.contains("\r")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }
}
