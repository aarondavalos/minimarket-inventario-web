package com.cibertec.dto;

import java.math.BigDecimal;

public class DashboardResumenDTO {
    private long totalRojo;
    private long totalAmarillo;
    private long totalVerde;
    private long stockBajo;
    private BigDecimal valorEnRiesgo = BigDecimal.ZERO;

    public DashboardResumenDTO() {}

    public long getTotalRojo() { return totalRojo; }
    public void setTotalRojo(long totalRojo) { this.totalRojo = totalRojo; }

    public long getTotalAmarillo() { return totalAmarillo; }
    public void setTotalAmarillo(long totalAmarillo) { this.totalAmarillo = totalAmarillo; }

    public long getTotalVerde() { return totalVerde; }
    public void setTotalVerde(long totalVerde) { this.totalVerde = totalVerde; }

    public long getStockBajo() { return stockBajo; }
    public void setStockBajo(long stockBajo) { this.stockBajo = stockBajo; }

    public BigDecimal getValorEnRiesgo() { return valorEnRiesgo; }
    public void setValorEnRiesgo(BigDecimal valorEnRiesgo) { this.valorEnRiesgo = valorEnRiesgo; }
}
