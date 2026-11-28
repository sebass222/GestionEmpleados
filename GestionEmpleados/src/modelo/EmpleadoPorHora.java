package modelo;
public class EmpleadoPorHora extends Empleado {
    private static final double PAGO_POR_HORA = 100;
    private int horasTrabajadas;
    public EmpleadoPorHora(String nombre, String apellido, String cedula,
                           int hijos, int horasTrabajadas) {
        super(nombre, apellido, cedula, hijos);
        this.horasTrabajadas = horasTrabajadas;
    }
    @Override
    public double calcularSueldo() {
        return horasTrabajadas * PAGO_POR_HORA;
    }
    @Override
    public String getTipo() {
        return "Por hora";
    }
    @Override
    public String getDetalle() {
        return horasTrabajadas + " horas";
    }
    public int getHorasTrabajadas() {
        return horasTrabajadas;
    }
}
