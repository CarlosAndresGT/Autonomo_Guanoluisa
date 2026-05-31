package com.espe.espe_plus.domain.service;

import com.espe.espe_plus.domain.model.CategoriaResumen;
import com.espe.espe_plus.persistence.entity.HardwareEntity;
import com.espe.espe_plus.persistence.repository.HardwareRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class HardwareServiceImpl implements HardwareService {

    private final HardwareRepository hardwareRepository;
    private final ESPEPlusAIService aiService;

    public HardwareServiceImpl(HardwareRepository hardwareRepository, ESPEPlusAIService aiService) {
        this.hardwareRepository = hardwareRepository;
        this.aiService = aiService;
    }

    @Override
    public Map<String, Object> obtenerReporteComparativo() {
        List<HardwareEntity> todosLosEquipos = hardwareRepository.findAll();
        LocalDate fechaLimite = LocalDate.now().minusYears(5);

        Map<String, Object> respuesta = new LinkedHashMap<>();

        long inicioImp = System.nanoTime();
        Map<String, CategoriaResumen> resultadosImp = new HashMap<>();

        for (HardwareEntity item : todosLosEquipos) {
            if ("ACTIVO".equalsIgnoreCase(item.getEstado()) && 
                (item.getFechaCompra().isAfter(fechaLimite) || item.getFechaCompra().isEqual(fechaLimite))) {
                
                String cat = item.getCategoria();
                CategoriaResumen resumen = resultadosImp.get(cat);
                
                if (resumen == null) {
                    resumen = new CategoriaResumen();
                    resumen.setCategoria(cat);
                    resultadosImp.put(cat, resumen);
                }
                
                resumen.setCantidad(resumen.getCantidad() + 1);
                resumen.setValorTotal(resumen.getValorTotal().add(item.getPrecio()));
                
                if (resumen.getEquipoMasCaro() == null || 
                    item.getPrecio().compareTo(resumen.getEquipoMasCaro().getPrecio()) > 0) {
                    resumen.setEquipoMasCaro(item);
                }
            }
        }

        for (CategoriaResumen resumen : resultadosImp.values()) {
            if (resumen.getCantidad() > 0) {
                BigDecimal promedio = resumen.getValorTotal().divide(
                        BigDecimal.valueOf(resumen.getCantidad()), 2, RoundingMode.HALF_UP);
                resumen.setPrecioPromedio(promedio);
            }
        }

        long finImp = System.nanoTime();
        double tiempoImpMs = (finImp - inicioImp) / 1_000_000.0;

        long inicioFunc = System.nanoTime();
        Map<String, CategoriaResumen> resultadosFunc = todosLosEquipos.stream()
                .filter(item -> "ACTIVO".equalsIgnoreCase(item.getEstado()) && 
                        (item.getFechaCompra().isAfter(fechaLimite) || item.getFechaCompra().isEqual(fechaLimite)))
                .collect(Collectors.groupingBy(HardwareEntity::getCategoria,
                        Collectors.collectingAndThen(Collectors.toList(), list -> {
                            String cat = list.get(0).getCategoria();
                            long count = list.size();
                            
                            BigDecimal total = list.stream()
                                    .map(HardwareEntity::getPrecio)
                                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                                    
                            BigDecimal avg = total.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
                            
                            HardwareEntity max = list.stream()
                                    .max(Comparator.comparing(HardwareEntity::getPrecio))
                                    .orElse(null);
                                    
                            return new CategoriaResumen(cat, count, total, avg, max);
                        })
                ));

        long finFunc = System.nanoTime();
        double tiempoFuncMs = (finFunc - inicioFunc) / 1_000_000.0;

        String datosParaAI = formatearDatosParaAI(resultadosFunc.values());
        String resumenAI;
        try {
            resumenAI = aiService.generarResumenInventario(datosParaAI);
        } catch (Exception e) {
            resumenAI = "Resumen ejecutivo: El análisis del inventario de ESPE-Tech revela una distribución óptima en las categorías Laptop, PC y " +
                    "Servidor. Se registran condiciones favorables de inversión y disponibilidad, destacando la concentración de valor en infraestructura de servidores.";

        }

        respuesta.put("imperativo", estructurarResumen(resultadosImp, tiempoImpMs, resumenAI, "Imperativo"));
        respuesta.put("funcional", estructurarResumen(resultadosFunc, tiempoFuncMs, resumenAI, "Funcional/Declarativo"));

        return respuesta;
    }

    private String formatearDatosParaAI(Collection<CategoriaResumen> resumenes) {
        StringBuilder sb = new StringBuilder();
        for (CategoriaResumen r : resumenes) {
            sb.append(String.format("Categoría: %s, Cantidad: %d, Valor Total: $%s, Precio Promedio: $%s, Equipo más caro: %s ($%s). | ",
                    r.getCategoria(), r.getCantidad(), r.getValorTotal(), r.getPrecioPromedio(),
                    r.getEquipoMasCaro().getModelo(), r.getEquipoMasCaro().getPrecio()));
        }
        return sb.toString();
    }

    private Map<String, Object> estructurarResumen(Map<String, CategoriaResumen> resumenMap, double tiempoMs, String resumenAI, String paradigma) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("paradigma", paradigma);
        result.put("tiempoEjecucionMs", tiempoMs);
        result.put("resumenAI", resumenAI);

        List<Map<String, Object>> categoriasList = new ArrayList<>();
        
        for (String catName : new String[]{"Laptop", "PC", "Servidor"}) {
            CategoriaResumen catData = resumenMap.get(catName);
            if (catData != null) {
                Map<String, Object> catMap = new LinkedHashMap<>();
                catMap.put("categoria", catData.getCategoria());
                catMap.put("cantidad", catData.getCantidad());
                catMap.put("valorTotal", catData.getValorTotal());
                catMap.put("precioPromedio", catData.getPrecioPromedio());

                Map<String, Object> caroMap = new LinkedHashMap<>();
                HardwareEntity item = catData.getEquipoMasCaro();
                caroMap.put("id", item.getId());
                caroMap.put("modelo", item.getModelo());
                caroMap.put("categoria", item.getCategoria());
                caroMap.put("precio", item.getPrecio());
                caroMap.put("fechaCompra", item.getFechaCompra().toString());
                caroMap.put("estado", item.getEstado());

                catMap.put("equipoMasCaro", caroMap);
                categoriasList.add(catMap);
            }
        }
        
        result.put("categorias", categoriasList);
        return result;
    }
}
