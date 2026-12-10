package com.tiendavirtual.model;

/** Estado de conservación del producto. */
public enum Condicion {
    NUEVO("Nuevo"),
    COMO_NUEVO("Como nuevo"),
    BUENO("Usado - buen estado"),
    ACEPTABLE("Usado - aceptable");

    private final String etiqueta;

    Condicion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
