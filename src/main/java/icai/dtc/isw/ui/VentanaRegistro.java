package icai.dtc.isw.ui;

import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import icai.dtc.isw.client.ClienteUsuarios;
import icai.dtc.isw.controler.GestorUsuarios;

public class VentanaRegistro extends JFrame {

    private JTextField txtEmail;
    private JPasswordField txtPassword;
    private JButton btnRegistrar;
    private JButton btnVolverLogin;
    private ClienteUsuarios gestorUsuarios; //ahora el login va por el servidor

    public VentanaRegistro() {
        gestorUsuarios = new ClienteUsuarios();

        setTitle(" dressB - Registro de Usuario ");
        setSize(400, 260);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Panel principal
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 15));
        panel.setBackground(Tema.CREMA); // fondo crema de la app
        panel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel lblEmail = Tema.getInstancia().crearEtiquetaNegrita("Correo electrónico:"); 
        txtEmail = new JTextField();
        Tema.getInstancia().estilizarCampoTexto(txtEmail);

        JLabel lblPassword = Tema.getInstancia().crearEtiquetaNegrita("Contraseña:");
        txtPassword = new JPasswordField();
        Tema.getInstancia().estilizarCampoTexto(txtPassword);

        btnRegistrar = Tema.getInstancia().crearBoton("Registrarse"); 
        btnVolverLogin = Tema.getInstancia().crearBoton("Volver al Login"); 

        panel.add(lblEmail);
        panel.add(txtEmail);
        panel.add(lblPassword);
        panel.add(txtPassword);
        panel.add(btnVolverLogin);
        panel.add(btnRegistrar);

        add(panel);

        // Registrar usuario
        // valida campos obligatorios, llama al controlador y captura errores
        btnRegistrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String email = txtEmail.getText().trim();
                String password = new String(txtPassword.getPassword()).trim();

                if (email.isEmpty() || password.isEmpty()) {
                    Tema.getInstancia().mostrarAviso(VentanaRegistro.this, "Por favor, rellena todos los campos.", "Campos incompletos", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                try {
                    boolean registrado = gestorUsuarios.registrar(email, password);
                    if (registrado) {
                        Tema.getInstancia().mostrarAviso(VentanaRegistro.this, "¡Usuario registrado con éxito!", "Registro Completado", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                        new VentanaLogin().setVisible(true);
                    }
                } catch (IllegalArgumentException ex) {
                    // Correo duplicado
                    Tema.getInstancia().mostrarAviso(VentanaRegistro.this, ex.getMessage(), "Error de Registro", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    Tema.getInstancia().mostrarAviso(VentanaRegistro.this, "Error de conexión con la base de datos: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });


        // Evento para cerrar el registro y volver a la pantalla de login
        btnVolverLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new VentanaLogin().setVisible(true);
            }
        });
    }
}