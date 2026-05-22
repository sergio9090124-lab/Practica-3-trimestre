package es.Studium;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class BajaOrganismo extends WindowAdapter implements ActionListener 
{
    Frame ventana = new Frame("Baja Organismo");
    Choice choOrganismos = new Choice();
    Button btnEliminar = new Button("Eliminar");
    Dialog dlgMsj = new Dialog(ventana, "Aviso", true);
    Label lblMsj = new Label("");
    Button btnOk = new Button("Aceptar");

    public BajaOrganismo() 
    {
        ventana.setLayout(new FlowLayout());
        ventana.setSize(300, 150);
        ventana.addWindowListener(this);
        rellenar();
        ventana.add(choOrganismos);
        ventana.add(btnEliminar);
        dlgMsj.setLayout(new FlowLayout());
        dlgMsj.setSize(250, 100);
        dlgMsj.add(lblMsj);
        dlgMsj.add(btnOk);
        btnEliminar.addActionListener(this);
        btnOk.addActionListener(this);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }

    private void rellenar() 
    {
        try {
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
            ResultSet rs = con.createStatement().executeQuery("SELECT nombreOrganismo FROM organismos");
            choOrganismos.removeAll();
            while (rs.next()) choOrganismos.add(rs.getString("nombreOrganismo"));
            con.close();
        } catch (SQLException ex) {}
    }

    public void actionPerformed(ActionEvent e) 
    {
        if (e.getSource().equals(btnEliminar)) 
        {
            try {
                Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
                PreparedStatement ps = con.prepareStatement("DELETE FROM organismos WHERE nombreOrganismo = ?");
                ps.setString(1, choOrganismos.getSelectedItem());
                ps.executeUpdate();
                lblMsj.setText("Borrado con éxito");
                FicheroLog.registrarMovimiento("Baja realizada: " + ps);
                rellenar();
                con.close();
            } catch (SQLException ex) {
                FicheroLog.registrarMovimiento("Error al realizar baja de la tabla Organismos (Registro vinculado)");
                lblMsj.setText("Error: Registro vinculado");
            }
            dlgMsj.setVisible(true);
        }
        else if (e.getSource().equals(btnOk)) 
        {
            dlgMsj.setVisible(false);
        }
    }

    public void windowClosing(WindowEvent e) { ventana.dispose(); }
}