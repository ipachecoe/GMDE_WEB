package com.liverpool.fourpl.mkp.action;

import com.liverpool.fourpl.beans.Capacidad;

public class CapacidadTriple {
    private Capacidad total;
    private Capacidad consumida;
    private Integer restante;

    public CapacidadTriple(Capacidad total, Capacidad consumida, Integer restante) {
        this.total = total;
        this.consumida = consumida;
        this.restante = restante;
    }

    public Capacidad getTotal() {
        return total;
    }

    public Capacidad getConsumida() {
        return consumida;
    }

    public Integer getRestante() {
        return restante;
    }
}
