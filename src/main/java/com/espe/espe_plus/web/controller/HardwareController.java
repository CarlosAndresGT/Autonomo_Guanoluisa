package com.espe.espe_plus.web.controller;

import com.espe.espe_plus.domain.service.HardwareService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/hardware")
public class HardwareController {

    private final HardwareService hardwareService;

    public HardwareController(HardwareService hardwareService) {
        this.hardwareService = hardwareService;
    }

    @GetMapping("/inventario/comparativa")
    public ResponseEntity<Map<String, Object>> obtenerComparativa() {
        Map<String, Object> reporte = hardwareService.obtenerReporteComparativo();
        return ResponseEntity.ok(reporte);
    }
}
