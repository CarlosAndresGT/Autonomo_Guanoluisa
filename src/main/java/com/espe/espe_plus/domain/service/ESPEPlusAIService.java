package com.espe.espe_plus.domain.service;

import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;

@AiService
public interface ESPEPlusAIService {
    @UserMessage("""
            Genera un resumen analítico muy breve del inventario de hardware de ESPE-Tech.
            Los datos analizados por categoría son:
            {{datos}}
            Proporciona una conclusión ejecutiva y técnica en un solo párrafo corto de menos de 120 caracteres.
            """)
    String generarResumenInventario(@V("datos") String datos);
}
