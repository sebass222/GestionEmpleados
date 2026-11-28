package modelo;
public class EmpleadoTemporal extends Empleado {

    private static final double SUELDO_BASE = 18000;
    private static final double BONO_POR_HIJO = 1000;
    private String fechaIngreso;
    private String fechaFin;
    public EmpleadoTemporal(String nombre, String apellido, String cedula,
                            int hijos, String fechaIngreso, String fechaFin) {
        super(nombre, apellido, cedula, hijos);
        this.fechaIngreso = fechaIngreso;
        this.fechaFin = fechaFin;
    }
    @Override
    public double calcularSueldo() {
        return SUELDO_BASE + (hijos * BONO_POR_HIJO);
    }
    @Override
    public String getTipo() {
        return "Temporal";
    }
    @Override
    public String getDetalle() {
        return fechaIngreso + " al " + fechaFin;
    }
    public String getFechaIngreso() {
        return fechaIngreso;
    }
    public String getFechaFin() {
        return fechaFin;
    }
}
