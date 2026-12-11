package cl.duoc.huellasur.model;

import cl.duoc.huellasur.exception.ValidacionException;
import cl.duoc.huellasur.util.ValidadorUtil;

public abstract class AtencionVeterinaria implements ICalculableCosto {
    private String codigoFicha;
    private String motivoConsulta;
    private double pesoKg;
    private int edadAnios;
    private EstadoAtencion estado;
    private Tutor tutor;

    public AtencionVeterinaria(String codigoFicha, String motivoConsulta, double pesoKg,
                               int edadAnios, EstadoAtencion estado, Tutor tutor) throws ValidacionException {
        setCodigoFicha(codigoFicha);
        setMotivoConsulta(motivoConsulta);
        setPesoKg(pesoKg);
        setEdadAnios(edadAnios);
        this.estado = (estado != null) ? estado : EstadoAtencion.INGRESADA;
        setTutor(tutor);
    }

    public abstract String getTipoEspecie();
    public abstract String getResumenClinico();

    public String getCodigoFicha() {
        return codigoFicha;
    }

    public void setCodigoFicha(String codigoFicha) throws ValidacionException {
        ValidadorUtil.validarCodigoFicha(codigoFicha);
        this.codigoFicha = codigoFicha.toUpperCase();
    }

    public String getMotivoConsulta() {
        return motivoConsulta;
    }

    public void setMotivoConsulta(String motivoConsulta) throws ValidacionException {
        ValidadorUtil.validarTextoNoVacio(motivoConsulta, "Motivo de consulta");
        this.motivoConsulta = motivoConsulta.trim();
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) throws ValidacionException {
        ValidadorUtil.validarPeso(pesoKg);
        this.pesoKg = pesoKg;
    }

    public int getEdadAnios() {
        return edadAnios;
    }

    public void setEdadAnios(int edadAnios) throws ValidacionException {
        ValidadorUtil.validarEdad(edadAnios);
        this.edadAnios = edadAnios;
    }

    public EstadoAtencion getEstado() {
        return estado;
    }

    public void setEstado(EstadoAtencion estado) {
        this.estado = estado;
    }

    public Tutor getTutor() {
        return tutor;
    }

    public void setTutor(Tutor tutor) throws ValidacionException {
        if (tutor == null) {
            throw new ValidacionException("Toda atención veterinaria debe estar asociada a un tutor.");
        }
        this.tutor = tutor;
    }
}
