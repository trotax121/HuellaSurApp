# Clínica Veterinaria HuellaSur — Gestión de Atenciones (DSY1102)

Aplicación de escritorio desarrollada en **Java 17 + JavaFX 21 + Maven + MySQL 8.0 (JDBC)** para la Evaluación Final Transversal (EFT) de Programación Orientada a Objetos.

## Integrantes (Grupo 8)
- **Agustín Nicolás Cáceres Osorio**
- **Alan Droguett Lara**

## Características Técnicas y Reglas de Negocio
- **Modelo POO (EA1):** Clase abstracta `AtencionVeterinaria` con herencia hacia `AtencionCanina` y `AtencionFelina`, interfaz `Certificable` (`generarResumenClinico()`), polimorfismo en `calcularCostoFinal()`, validaciones con excepciones personalizadas y estados ordenados (`Ingresada → En atención → Finalizada → Retirada`).
- **Interfaz Gráfica MVC (EA2):** JavaFX con `ObservableList`, búsqueda en tiempo real y hoja de estilos CSS cálida acorde al contexto veterinario (**Variante I1**).
- **Persistencia Relacional (EA3):** Base de datos MySQL normalizada con patrón **DAO / Repository** y sentencias parametrizadas (`PreparedStatement`).
- **Regla de Negocio (Variante R2):** Límite máximo de **3 atenciones veterinarias por tutor registrado**.

## Ejecución rápida en Laboratorio Duoc UC
1. Abrir **MySQL Workbench**, cargar y ejecutar el script `database/huellasur_db.sql`.
2. Verificar las credenciales de conexión en `src/main/java/cl/duoc/huellasur/util/ConexionDB.java`.
3. Abrir el proyecto en **IntelliJ IDEA**, sincronizar Maven y ejecutar la clase **`Launcher.java`**.

---
---
*Proyecto redy para la defens*
