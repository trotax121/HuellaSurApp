package cl.duoc.huellasur.model;

import cl.duoc.huellasur.exception.ValidacionException;
import cl.duoc.huellasur.util.ValidadorUtil;

public class Tutor {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Tutor(String rut, String nombreCompleto, String telefono) throws ValidacionException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) throws ValidacionException {
        ValidadorUtil.validarRut(rut);
        this.rut = rut.toUpperCase();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) throws ValidacionException {
        ValidadorUtil.validarTextoNoVacio(nombreCompleto, "Nombre del tutor");
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws ValidacionException {
        ValidadorUtil.validarTelefono(telefono);
        this.telefono = telefono;
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
