package modelo;
public class EmpleadoPermanente extends Empleado {

    private static final double SUELDO_BASE = 20000;
    private static final double BONO_POR_HIJO = 1000;
    private static final double BONO_POR_ANIO = 1000;
    private int antiguedad;
    
    public EmpleadoPermanente(String nombre, String apellido, String cedula,
                              int hijos, int antiguedad) {
        super(nombre, apellido, cedula, hijos);
        this.antiguedad = antiguedad;
    }
    @Override
    public double calcularSueldo() {
        return SUELDO_BASE + (hijos * BONO_POR_HIJO) + (antiguedad * BONO_POR_ANIO);
    }
    @Override
    public String getTipo() {
        return "Permanente";
    }
    @Override
    public String getDetalle() {
        return antiguedad + " años de antigüedad";
    }
    public int getAntiguedad() {
        return antiguedad;
    }
}
