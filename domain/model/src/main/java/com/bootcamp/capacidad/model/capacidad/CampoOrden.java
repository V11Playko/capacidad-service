package com.bootcamp.capacidad.model.capacidad;

import com.bootcamp.capacidad.model.exception.CampoOrdenInvalidoException;

public enum CampoOrden {
    NOMBRE("nombre"),
    CANTIDAD_TECNOLOGIAS("cantidadTecnologias");

    private final String valor;

    CampoOrden(String valor) {
        this.valor = valor;
    }

    public static CampoOrden desde(String valor) {
        for (CampoOrden campo : values()) {
            if (campo.valor.equalsIgnoreCase(valor)) {
                return campo;
            }
        }
        throw new CampoOrdenInvalidoException();
    }
}
