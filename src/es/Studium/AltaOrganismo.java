package es.Studium;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AltaOrganismo extends WindowAdapter implements ActionListener 
{
    Frame ventana = new Frame("Nuevo Organismo");
    Label lblNombre = new Label("Nombre:");
    TextField txtNombre = new TextField(20);
    Label lblDesc = new Label("Descripción:");
    TextField txtDesc = new TextField(20);
    Button btnGuardar = new Button("Guardar");
    Dialog dlgMensaje = new Dialog(ventana, "Aviso", true);
    Label lblMensaje = new Label("");
    Button btnAceptar = new Button("Aceptar");

    public AltaOrganismo() 
    {
        ventana.setLayout(new FlowLayout());
        ventana.setSize(250, 200);
        ventana.addWindowListener(this);
        ventana.add(lblNombre);
        ventana.add(txtNombre);
        ventana.add(lblDesc);
        ventana.add(txtDesc);
        ventana.add(btnGuardar);
        dlgMensaje.setLayout(new FlowLayout());
        dlgMensaje.setSize(200, 100);
        dlgMensaje.add(lblMensaje);
        dlgMensaje.add(btnAceptar);
        dlgMensaje.setLocationRelativeTo(ventana);
        btnGuardar.addActionListener(this);
        btnAceptar.addActionListener(this);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }

    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource().equals(btnGuardar)) 
        {
            try 
            {           
                Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
                String sql = "INSERT INTO organismos (nombreOrganismo, descripcionOrganismo) VALUES (?, ?)";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, txtNombre.getText());
                ps.setString(2, txtDesc.getText());
                ps.executeUpdate();
                FicheroLog.registrarMovimiento("Alta realizada: " + sql);
                lblMensaje.setText("Guardado con éxito");
                dlgMensaje.setVisible(true);
                ps.close();
                con.close();
            } 
            catch (SQLException ex) 
            {
                FicheroLog.registrarMovimiento("Error al realizar alta en tabla Organismos");
                lblMensaje.setText("Error en la BD");
                dlgMensaje.setVisible(true);
            }
        }
        else if (e.getSource().equals(btnAceptar))
        {
            dlgMensaje.setVisible(false);
            ventana.dispose();
        }
    }

    public void windowClosing(WindowEvent e)
    {
        if (dlgMensaje.isVisible()) dlgMensaje.setVisible(false);
        else ventana.dispose();
    }
}