package com.espe.espe_plus.config;

import com.espe.espe_plus.persistence.entity.HardwareEntity;
import com.espe.espe_plus.persistence.repository.HardwareRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
public class DataLoader implements CommandLineRunner {

    private final HardwareRepository hardwareRepository;

    public DataLoader(HardwareRepository hardwareRepository) {
        this.hardwareRepository = hardwareRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (hardwareRepository.count() == 0) {
            cargarDatos();
        }
    }

    @Transactional
    public void cargarDatos() {
        System.out.println("Ingresando 10,000 registros de hardware en la base de datos");
        long start = System.currentTimeMillis();
        
        List<HardwareEntity> items = new ArrayList<>();
        Random random = new Random();
        
        String[] categorias = {"Laptop", "PC", "Servidor"};
        String[] estados = {"ACTIVO", "DEBAJA"};
        
        for (int i = 1; i <= 10000; i++) {
            String categoria = categorias[random.nextInt(categorias.length)];
            String estado = estados[random.nextInt(estados.length)];
            
            String modelo = categoria.toUpperCase() + "-ESPE-" + String.format("%05d", i);
            
            BigDecimal precio;
            if (categoria.equals("Laptop")) {
                precio = BigDecimal.valueOf(800 + random.nextDouble() * 2000);
            } else if (categoria.equals("PC")) {
                precio = BigDecimal.valueOf(400 + random.nextDouble() * 1200);
            } else {
                precio = BigDecimal.valueOf(3000 + random.nextDouble() * 7000);
            }
            precio = precio.setScale(2, java.math.RoundingMode.HALF_UP);
            
            int diasAtras = random.nextInt(365 * 7);
            LocalDate fechaCompra = LocalDate.now().minusDays(diasAtras);
            
            items.add(new HardwareEntity(modelo, categoria, precio, fechaCompra, estado));
        }

        int batchSize = 500;
        for (int i = 0; i < items.size(); i += batchSize) {
            int toIndex = Math.min(i + batchSize, items.size());
            List<HardwareEntity> batch = items.subList(i, toIndex);
            hardwareRepository.saveAll(batch);
        }
        
        long duration = System.currentTimeMillis() - start;
        System.out.println("Sembrado completado exitosamente: " + hardwareRepository.count() + " registros insertados en " + duration + " ms.");
    }
}
