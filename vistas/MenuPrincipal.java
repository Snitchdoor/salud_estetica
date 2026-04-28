package vistas;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import conexion.Conexion;

public class MenuPrincipal extends JFrame {
    DefaultTableModel modelo;
    JTable tabla;
    JTextField txtNombre, txtPeso, txtAltura, txtFiltro;

    public MenuPrincipal() {
        setTitle("Health & Style - Panel de Control");
        setSize(850, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(250, 218, 221));
        setLayout(null);

        JLabel titulo = new JLabel("Mis Registros de Salud", SwingConstants.CENTER);
        titulo.setFont(new Font("Serif", Font.ITALIC, 32));
        titulo.setForeground(new Color(192, 128, 129));
        titulo.setBounds(0, 20, 850, 50);
        add(titulo);

        // --- CAMPOS DE ENTRADA ---
        txtNombre = new JTextField();
        txtNombre.setBounds(50, 100, 220, 45);
        txtNombre.setBorder(BorderFactory.createTitledBorder("Nombre de Paciente"));
        add(txtNombre);

        txtPeso = new JTextField();
        txtPeso.setBounds(50, 160, 100, 45);
        txtPeso.setBorder(BorderFactory.createTitledBorder("Peso (kg)"));
        add(txtPeso);

        txtAltura = new JTextField();
        txtAltura.setBounds(170, 160, 100, 45);
        txtAltura.setBorder(BorderFactory.createTitledBorder("Altura (m)"));
        add(txtAltura);

        // --- BOTONES ---
        JButton btnCalcular = new JButton("Calcular e Insertar");
        btnCalcular.setBounds(50, 230, 220, 40);
        btnCalcular.setBackground(new Color(192, 128, 129));
        btnCalcular.setForeground(Color.WHITE);
        add(btnCalcular);

        JButton btnEliminar = new JButton("Eliminar Seleccionado");
        btnEliminar.setBounds(50, 280, 220, 40);
        btnEliminar.setBackground(new Color(210, 150, 150));
        btnEliminar.setForeground(Color.WHITE);
        add(btnEliminar);

        // --- FILTRO ---
        JLabel lblBuscar = new JLabel("Buscar por nombre:");
        lblBuscar.setBounds(320, 70, 150, 25);
        lblBuscar.setForeground(new Color(192, 128, 129));
        add(lblBuscar);

        txtFiltro = new JTextField();
        txtFiltro.setBounds(450, 70, 350, 25);
        txtFiltro.setBorder(BorderFactory.createLineBorder(new Color(192, 128, 129)));
        add(txtFiltro);

        // --- TABLA ---
        modelo = new DefaultTableModel();
        modelo.addColumn("ID");
        modelo.addColumn("Nombre");
        modelo.addColumn("IMC");
        modelo.addColumn("Resultado");
        tabla = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBounds(320, 100, 480, 400);
        add(scroll);

        // --- INICIALIZACIÓN Y EVENTOS ---
        mostrarDatos();

        txtFiltro.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                filtrar(txtFiltro.getText());
            }
        });

        btnCalcular.addActionListener(e -> guardarDato());
        btnEliminar.addActionListener(e -> eliminarRegistro());
    }

    public void mostrarDatos() {
        modelo.setRowCount(0);
        try {
            Connection cn = Conexion.conectar();
            Statement st = cn.createStatement();
            ResultSet rs = st.executeQuery("SELECT id, nombre, imc, resultado FROM pacientes");
            while (rs.next()) {
                Object[] fila = {
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    String.format("%.2f", rs.getDouble("imc")), // Forzamos mostrar decimales
                    rs.getString("resultado")
                };
                modelo.addRow(fila);
            }
        } catch (SQLException e) { System.err.println(e); }
    }

    private void guardarDato() {
        try {
            String nombre = txtNombre.getText();
            double peso = Double.parseDouble(txtPeso.getText());
            double altura = Double.parseDouble(txtAltura.getText());
            
            // CORRECCIÓN: Cálculo de IMC con double para evitar el 0.00
            double imc = peso / (altura * altura);
            
            String estado;
            if (imc < 18.5) estado = "Bajo peso";
            else if (imc < 25) estado = "Normal";
            else if (imc < 30) estado = "Sobrepeso";
            else estado = "Obesidad";

            Connection cn = Conexion.conectar();
            PreparedStatement pst = cn.prepareStatement(
                "INSERT INTO pacientes (nombre, altura, peso, imc, resultado) VALUES (?,?,?,?,?)");
            pst.setString(1, nombre);
            pst.setDouble(2, altura);
            pst.setDouble(3, peso);
            pst.setDouble(4, imc);
            pst.setString(5, estado);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(null, "¡Registro Guardado!");
            limpiar();
            mostrarDatos();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Error: Revisa que el peso y altura sean números (ej: 1.70)");
        }
    }

    public void filtrar(String consulta) {
        modelo.setRowCount(0);
        try {
            Connection cn = Conexion.conectar();
            PreparedStatement pst = cn.prepareStatement("SELECT id, nombre, imc, resultado FROM pacientes WHERE nombre LIKE ?");
            pst.setString(1, "%" + consulta + "%");
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                Object[] fila = {
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    String.format("%.2f", rs.getDouble("imc")),
                    rs.getString("resultado")
                };
                modelo.addRow(fila);
            }
        } catch (Exception e) { System.err.println(e); }
    }

    public void eliminarRegistro() {
        int fila = tabla.getSelectedRow();
        if (fila >= 0) {
            int confirm = JOptionPane.showConfirmDialog(null, "¿Eliminar este registro?");
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    String id = tabla.getValueAt(fila, 0).toString();
                    Connection cn = Conexion.conectar();
                    PreparedStatement pst = cn.prepareStatement("DELETE FROM pacientes WHERE id = ?");
                    pst.setString(1, id);
                    pst.executeUpdate();
                    mostrarDatos();
                } catch (Exception e) { System.err.println(e); }
            }
        } else {
            JOptionPane.showMessageDialog(null, "Selecciona una fila primero");
        }
    }

    private void limpiar() {
        txtNombre.setText("");
        txtPeso.setText("");
        txtAltura.setText("");
    }
}