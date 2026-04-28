package vistas;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import conexion.Conexion;

public class Login extends JFrame {
    public Login() {
        setTitle("Health & Style - Login");
        setSize(350, 450);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(250, 218, 221)); // Rosa pastel
        setLayout(null);

        JLabel titulo = new JLabel("Bienvenida", SwingConstants.CENTER);
        titulo.setFont(new Font("Serif", Font.ITALIC, 28));
        titulo.setForeground(new Color(192, 128, 129)); 
        titulo.setBounds(0, 50, 350, 40);
        add(titulo);

        JTextField txtUser = new JTextField();
        txtUser.setBounds(75, 150, 200, 35);
        txtUser.setBorder(BorderFactory.createTitledBorder("Usuario"));
        add(txtUser);

        JPasswordField txtPass = new JPasswordField();
        txtPass.setBounds(75, 210, 200, 35);
        txtPass.setBorder(BorderFactory.createTitledBorder("Contraseña"));
        add(txtPass);

        JButton btnEntrar = new JButton("Entrar");
        btnEntrar.setBounds(125, 280, 100, 40);
        btnEntrar.setBackground(new Color(192, 128, 129));
        btnEntrar.setForeground(Color.WHITE);
        add(btnEntrar);

        // Lógica del botón
        btnEntrar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String user = txtUser.getText();
                String pass = new String(txtPass.getPassword());

                try {
                    Connection cn = Conexion.conectar();
                    PreparedStatement pst = cn.prepareStatement("SELECT * FROM usuarios WHERE usuario=? AND password=?");
                    pst.setString(1, user);
                    pst.setString(2, pass);
                    ResultSet rs = pst.executeQuery();

                    if (rs.next()) {
                    JOptionPane.showMessageDialog(null, "¡Bienvenida de nuevo!");
                    
                    // ESTO ES LO QUE DEBES AGREGAR:
                    MenuPrincipal mp = new MenuPrincipal(); 
                    mp.setVisible(true); // Abre la calculadora
                    dispose();           // Cierra el login
                    
                    } else {
                        JOptionPane.showMessageDialog(null, "Usuario o contraseña incorrectos");
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
                }
            }
        });
    }
}