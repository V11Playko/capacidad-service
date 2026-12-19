package com.bootcamp.capacidad.model.capacidad;

import com.bootcamp.capacidad.model.exception.DireccionInvalidaException;

public enum Direccion {
    ASC,
    DESC;

    public static Direccion desde(String valor) {
        for (Direccion direccion : values()) {
            if (direccion.name().equalsIgnoreCase(valor)) {
                return direccion;
            }
        }
        throw new DireccionInvalidaException();
    }
}
