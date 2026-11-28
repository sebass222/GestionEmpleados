package modelo;
public abstract class Empleado {
    protected String nombre;
    protected String apellido;
    protected String cedula;
    protected int hijos;

    public Empleado(String nombre, String apellido, String cedula, int hijos) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.cedula = cedula;
        this.hijos = hijos;
    }
    public abstract double calcularSueldo();
    public abstract String getTipo();
    public abstract String getDetalle();
    public String getNombre() {
        return nombre;
    }
    public String getApellido() {
        return apellido;
    }
    public String getCedula() {
        return cedula;
    }
    public int getHijos() {
        return hijos;
    }
}
