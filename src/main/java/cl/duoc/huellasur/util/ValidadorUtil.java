package cl.duoc.huellasur.util;

import cl.duoc.huellasur.exception.ValidacionException;

public class ValidadorUtil {

    public static void validarCodigoFicha(String codigo) throws ValidacionException {
        if (codigo == null || !codigo.matches("^HS-\\d{5}$")) {
            throw new ValidacionException("El código de ficha debe tener el formato HS-XXXXX (ej: HS-00101).");
        }
    }

    public static void validarRut(String rut) throws ValidacionException {
        if (rut == null || !rut.matches("^\\d{7,8}-[\\dkK]$")) {
            throw new ValidacionException("El RUT debe tener formato 12345678-9 o 12345678-K.");
        }
    }

    public static void validarTelefono(String telefono) throws ValidacionException {
        if (telefono == null || !telefono.matches("^9\\d{8}$")) {
            throw new ValidacionException("El teléfono debe tener 9 dígitos y comenzar con 9 (ej: 987654321).");
        }
    }

    public static void validarTextoNoVacio(String valor, String campo) throws ValidacionException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidacionException("El campo '" + campo + "' es obligatorio.");
        }
    }

    public static void validarPeso(double peso) throws ValidacionException {
        if (peso <= 0 || peso > 150) {
            throw new ValidacionException("El peso debe ser mayor a 0 kg y menor o igual a 150 kg.");
        }
    }

    public static void validarEdad(int edad) throws ValidacionException {
        if (edad < 0 || edad > 35) {
            throw new ValidacionException("La edad debe estar entre 0 y 35 años.");
        }
    }
}
