package vista;
import modelo.Empleado;
import modelo.EmpleadoPermanente;
import modelo.EmpleadoPorHora;
import modelo.EmpleadoTemporal;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
 
public class VentanaPrincipal extends JFrame {
    private static final int MAX_EMPLEADOS = 100;
    private Empleado[] empleados = new Empleado[MAX_EMPLEADOS];
    private int cantidad = 0; 
    private JTextField txtNombre, txtApellido, txtCedula, txtHijos;
    private JRadioButton rbPorHora, rbTemporal, rbPermanente;
    private JTextField txtHoras, txtFechaIngreso, txtFechaFin, txtAntiguedad;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private DecimalFormat formatoSueldo = new DecimalFormat("#,##0.00");
    private DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public VentanaPrincipal() {
        setTitle("Sistema de Gestión de Empleados");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null); // centrar en pantalla
        setLayout(new BorderLayout(10, 10));

        add(crearPanelFormulario(), BorderLayout.NORTH);
        add(crearPanelTabla(), BorderLayout.CENTER);

        actualizarCamposSegunTipo();
    }

    //interfaz
    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Datos del empleado"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNombre = new JTextField(15);
        txtApellido = new JTextField(15);
        txtCedula = new JTextField(15);
        txtHijos = new JTextField(15);
        // nombre y apellido
        agregarCampo(panel, gbc, "Nombre:", txtNombre, 0, 0);
        agregarCampo(panel, gbc, "Apellido:", txtApellido, 2, 0);
        // cédula e hijos
        agregarCampo(panel, gbc, "Cédula:", txtCedula, 0, 1);
        agregarCampo(panel, gbc, "Cantidad de hijos:", txtHijos, 2, 1);
        
        // tipo de empleado 
        rbPorHora = new JRadioButton("Por hora", true);
        rbTemporal = new JRadioButton("Temporal");
        rbPermanente = new JRadioButton("Planta permanente");

        ButtonGroup grupoTipo = new ButtonGroup();
        grupoTipo.add(rbPorHora);
        grupoTipo.add(rbTemporal);
        grupoTipo.add(rbPermanente);

        JPanel panelTipo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelTipo.add(rbPorHora);
        panelTipo.add(rbTemporal);
        panelTipo.add(rbPermanente);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Tipo de empleado:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        panel.add(panelTipo, gbc);
        gbc.gridwidth = 1;

        // Bloqueo de otros campos
        java.awt.event.ActionListener cambioTipo = e -> actualizarCamposSegunTipo();
        rbPorHora.addActionListener(cambioTipo);
        rbTemporal.addActionListener(cambioTipo);
        rbPermanente.addActionListener(cambioTipo);

        //campos propios de cada tipo
        txtHoras = new JTextField(15);
        txtFechaIngreso = new JTextField(15);
        txtFechaFin = new JTextField(15);
        txtAntiguedad = new JTextField(15);

        agregarCampo(panel, gbc, "Horas trabajadas:", txtHoras, 0, 3);
        agregarCampo(panel, gbc, "Antigüedad (años):", txtAntiguedad, 2, 3);
        agregarCampo(panel, gbc, "Fecha ingreso (dd/mm/aaaa):", txtFechaIngreso, 0, 4);
        agregarCampo(panel, gbc, "Fecha fin (dd/mm/aaaa):", txtFechaFin, 2, 4);

        //  botones
        JButton btnGuardar = new JButton("Guardar");
        JButton btnLimpiar = new JButton("Limpiar");
        JButton btnCalcular = new JButton("Calcular sueldo");
        JButton btnEliminar = new JButton("Eliminar");

        btnGuardar.addActionListener(e -> guardarEmpleado());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnCalcular.addActionListener(e -> mostrarSueldoSeleccionado());
        btnEliminar.addActionListener(e -> eliminarEmpleado());

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        panelBotones.add(btnGuardar);
        panelBotones.add(btnLimpiar);
        panelBotones.add(btnCalcular);
        panelBotones.add(btnEliminar);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 4;
        panel.add(panelBotones, gbc);

        return panel;
    }

    // colocar una etiqueta y su campo de texto en la cuadrícula
    private void agregarCampo(JPanel panel, GridBagConstraints gbc, String texto,
                              JTextField campo, int columna, int fila) {
        gbc.gridx = columna;
        gbc.gridy = fila;
        panel.add(new JLabel(texto), gbc);
        gbc.gridx = columna + 1;
        panel.add(campo, gbc);
    }

    private JScrollPane crearPanelTabla() {
        String[] columnas = {"Tipo", "Nombre", "Apellido", "Cédula", "Hijos", "Detalle", "Sueldo (Bs)"};

        // codigo para que no se pueda editar la tabla 
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(22);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createTitledBorder("Empleados registrados"));
        return scroll;
    }

    // Botón Guardar
    
    private void guardarEmpleado() {
        if (cantidad >= MAX_EMPLEADOS) {
            JOptionPane.showMessageDialog(this, "No hay espacio para más empleados.",
                    "Lista llena", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Empleado nuevo = crearEmpleadoDesdeFormulario();
        if (nuevo == null) {
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Desea guardar la información?", "Confirmar",
                JOptionPane.YES_NO_OPTION);

        if (respuesta == JOptionPane.YES_OPTION) {
            empleados[cantidad] = nuevo;
            cantidad++;
            agregarFilaATabla(nuevo);
            limpiarCampos();
            JOptionPane.showMessageDialog(this, "Datos almacenados correctamente.");
        }
    }

    // Botón Limpiar
    private void limpiarFormulario() {
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de limpiar los datos?", "Confirmar",
                JOptionPane.YES_NO_OPTION);

        if (respuesta == JOptionPane.YES_OPTION) {
            limpiarCampos();
        }
    }

    // Botón Calcular sueldo
    private void mostrarSueldoSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un empleado de la tabla.",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Empleado e = empleados[fila];
        JOptionPane.showMessageDialog(this,
                "Empleado: " + e.getNombre() + " " + e.getApellido()
                        + "\nTipo: " + e.getTipo()
                        + "\nSueldo: " + formatoSueldo.format(e.calcularSueldo()) + " Bs.",
                "Sueldo calculado", JOptionPane.INFORMATION_MESSAGE);
    }

    // Boton eliminar
    private void eliminarEmpleado() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un empleado para eliminar.",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Desea eliminar a " + empleados[fila].getNombre() + " "
                        + empleados[fila].getApellido() + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION);

        if (respuesta == JOptionPane.YES_OPTION) {
            // Se corren los elementos una posición a la izquierda para tapar el hueco
            for (int i = fila; i < cantidad - 1; i++) {
                empleados[i] = empleados[i + 1];
            }
            empleados[cantidad - 1] = null;
            cantidad--;
            modeloTabla.removeRow(fila);
        }
    }

    private Empleado crearEmpleadoDesdeFormulario() {
        String nombre = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();
        String cedula = txtCedula.getText().trim();

        if (nombre.isEmpty() || apellido.isEmpty() || cedula.isEmpty()) {
            mostrarError("Nombre, apellido y cédula son obligatorios.");
            return null;
        }
        if (!cedula.matches("\\d+")) {
            mostrarError("La cédula solo debe contener números.");
            return null;
        }
        if (cedulaRepetida(cedula)) {
            mostrarError("Ya existe un empleado con esa cédula.");
            return null;
        }

        int hijos;
        try {
            hijos = Integer.parseInt(txtHijos.getText().trim());
            if (hijos < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            mostrarError("La cantidad de hijos debe ser un número entero (0 o más).");
            return null;
        }

    
        if (rbPorHora.isSelected()) {
            try {
                int horas = Integer.parseInt(txtHoras.getText().trim());
                if (horas < 0) {
                    throw new NumberFormatException();
                }
                return new EmpleadoPorHora(nombre, apellido, cedula, hijos, horas);
            } catch (NumberFormatException ex) {
                mostrarError("Las horas trabajadas deben ser un número entero (0 o más).");
                return null;
            }

        } else if (rbTemporal.isSelected()) {
            try {
                LocalDate ingreso = LocalDate.parse(txtFechaIngreso.getText().trim(), formatoFecha);
                LocalDate fin = LocalDate.parse(txtFechaFin.getText().trim(), formatoFecha);
                if (fin.isBefore(ingreso)) {
                    mostrarError("La fecha de fin no puede ser anterior a la de ingreso.");
                    return null;
                }
                return new EmpleadoTemporal(nombre, apellido, cedula, hijos,
                        ingreso.format(formatoFecha), fin.format(formatoFecha));
            } catch (DateTimeParseException ex) {
                mostrarError("Las fechas deben tener el formato dd/mm/aaaa (ej: 15/03/2025).");
                return null;
            }

        } else {
            try {
                int antiguedad = Integer.parseInt(txtAntiguedad.getText().trim());
                if (antiguedad < 0) {
                    throw new NumberFormatException();
                }
                return new EmpleadoPermanente(nombre, apellido, cedula, hijos, antiguedad);
            } catch (NumberFormatException ex) {
                mostrarError("La antigüedad debe ser un número entero (0 o más).");
                return null;
            }
        }
    }

    // verificae si la cedula ya esta registrada
    private boolean cedulaRepetida(String cedula) {
        for (int i = 0; i < cantidad; i++) {
            if (empleados[i].getCedula().equals(cedula)) {
                return true;
            }
        }
        return false;
    }

    // Agrega una fila nueva a la tabla con los datos del empleado
    private void agregarFilaATabla(Empleado e) {
        modeloTabla.addRow(new Object[]{
                e.getTipo(),
                e.getNombre(),
                e.getApellido(),
                e.getCedula(),
                e.getHijos(),
                e.getDetalle(),
                formatoSueldo.format(e.calcularSueldo())
        });
    }

    // Habilita solo los campos que corresponden al tipo seleccionado
    private void actualizarCamposSegunTipo() {
        txtHoras.setEnabled(rbPorHora.isSelected());
        txtFechaIngreso.setEnabled(rbTemporal.isSelected());
        txtFechaFin.setEnabled(rbTemporal.isSelected());
        txtAntiguedad.setEnabled(rbPermanente.isSelected());
    }

    // Deja todos los campos vacíos y vuelve a seleccionar "Por hora"
    private void limpiarCampos() {
        txtNombre.setText("");
        txtApellido.setText("");
        txtCedula.setText("");
        txtHijos.setText("");
        txtHoras.setText("");
        txtFechaIngreso.setText("");
        txtFechaFin.setText("");
        txtAntiguedad.setText("");
        rbPorHora.setSelected(true);
        actualizarCamposSegunTipo();
        txtNombre.requestFocus();
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
