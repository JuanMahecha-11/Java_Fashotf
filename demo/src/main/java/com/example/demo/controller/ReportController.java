package com.example.demo.controller;

import com.example.demo.service.ReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Controller
@RequestMapping("/admin/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("ordersByState", reportService.ordersByState());
        model.addAttribute("usersByRole", reportService.usersByRole());
        model.addAttribute("revenueByRestaurant", reportService.revenueByRestaurant());
        return "admin/reports";
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(@RequestParam String type) {
        List<Object[]> rows;
        String header;
        String filename;
        switch (type) {
            case "orders" -> {
                rows = reportService.ordersByState();
                header = "Estado,Cantidad de pedidos,Valor total";
                filename = "reporte_pedidos_por_estado.csv";
            }
            case "users" -> {
                rows = reportService.usersByRole();
                header = "Rol,Cantidad de usuarios";
                filename = "reporte_usuarios_por_rol.csv";
            }
            case "revenue" -> {
                rows = reportService.revenueByRestaurant();
                header = "ID Restaurante,Restaurante,Pedidos,Ingresos";
                filename = "reporte_ingresos_restaurante.csv";
            }
            default -> throw new IllegalArgumentException("El tipo de reporte no es válido.");
        }
        StringBuilder csv = new StringBuilder("\uFEFF").append(header).append("\r\n");
        for (Object[] row : rows) {
            for (int index = 0; index < row.length; index++) {
                if (index > 0) {
                    csv.append(',');
                }
                csv.append(csvValue(row[index]));
            }
            csv.append("\r\n");
        }
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    private String csvValue(Object value) {
        String text = value == null ? "" : value.toString();
        if (!text.isEmpty() && "=+-@".indexOf(text.charAt(0)) >= 0) {
            text = "'" + text;
        }
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }
}
