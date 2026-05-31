package com.espe.espe_plus.domain.model;

import com.espe.espe_plus.persistence.entity.HardwareEntity;
import java.math.BigDecimal;

public class CategoriaResumen {
    private String categoria;
    private long cantidad;
    private BigDecimal valorTotal;
    private BigDecimal precioPromedio;
    private HardwareEntity equipoMasCaro;

    public CategoriaResumen() {
        this.valorTotal = BigDecimal.ZERO;
        this.precioPromedio = BigDecimal.ZERO;
        this.cantidad = 0;
    }

    public CategoriaResumen(String categoria, long cantidad, BigDecimal valorTotal, BigDecimal precioPromedio, HardwareEntity equipoMasCaro) {
        this.categoria = categoria;
        this.cantidad = cantidad;
        this.valorTotal = valorTotal;
        this.precioPromedio = precioPromedio;
        this.equipoMasCaro = equipoMasCaro;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public long getCantidad() {
        return cantidad;
    }

    public void setCantidad(long cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public BigDecimal getPrecioPromedio() {
        return precioPromedio;
    }

    public void setPrecioPromedio(BigDecimal precioPromedio) {
        this.precioPromedio = precioPromedio;
    }

    public HardwareEntity getEquipoMasCaro() {
        return equipoMasCaro;
    }

    public void setEquipoMasCaro(HardwareEntity equipoMasCaro) {
        this.equipoMasCaro = equipoMasCaro;
    }
}
