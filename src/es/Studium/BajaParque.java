package es.Studium;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class BajaParque extends WindowAdapter implements ActionListener 
{
    Frame ventana = new Frame("Eliminar Parque");
    Choice choParques = new Choice();
    Button btnEliminar = new Button("Eliminar");
    Dialog dlgConf = new Dialog(ventana, "Confirmar", true);
    Button btnSi = new Button("Si");
    Button btnNo = new Button("No");
    Dialog dlgMsj = new Dialog(ventana, "Resultado", true);
    Label lblMsj = new Label("");
    Button btnOk = new Button("Aceptar");

    public BajaParque() 
    {
        ventana.setLayout(new FlowLayout());
        ventana.setSize(300, 150);
        ventana.addWindowListener(this);
        rellenarChoice();
        ventana.add(new Label("ID Parque:")); ventana.add(choParques);
        ventana.add(btnEliminar);
        dlgConf.setLayout(new FlowLayout()); dlgConf.setSize(250, 100);
        dlgConf.add(new Label("¿Seguro que desea borrar?")); dlgConf.add(btnSi); dlgConf.add(btnNo);
        dlgMsj.setLayout(new FlowLayout()); dlgMsj.setSize(200, 100);
        dlgMsj.add(lblMsj); dlgMsj.add(btnOk);
        btnEliminar.addActionListener(this); btnSi.addActionListener(this); 
        btnNo.addActionListener(this); btnOk.addActionListener(this);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }

    void rellenarChoice() 
    {
        try {
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
            ResultSet rs = con.createStatement().executeQuery("SELECT idParque FROM parques");
            choParques.removeAll();
            while (rs.next()) choParques.add(String.valueOf(rs.getInt("idParque")));
            con.close();
        } catch (SQLException ex) {}
    }

    public void actionPerformed(ActionEvent e) 
    {
        if (e.getSource().equals(btnEliminar)) dlgConf.setVisible(true);
        else if (e.getSource().equals(btnNo)) dlgConf.setVisible(false);
        else if (e.getSource().equals(btnSi)) 
        {
            dlgConf.setVisible(false);
            try {
                Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
                PreparedStatement ps = con.prepareStatement("DELETE FROM parques WHERE idParque = ?");
                ps.setInt(1, Integer.parseInt(choParques.getSelectedItem()));
                ps.executeUpdate();
                con.close();
                rellenarChoice();
                lblMsj.setText("Parque eliminado");
                FicheroLog.registrarMovimiento("Baja realizada: " + ps);
            } catch (SQLException ex) {
            	FicheroLog.registrarMovimiento("Error al realizar baja en tabla Parques");
                lblMsj.setText("Error al eliminar");
            }
            dlgMsj.setVisible(true);
        }
        else if (e.getSource().equals(btnOk)) 
        {
            dlgMsj.setVisible(false);
            ventana.dispose();
        }
    }

    public void windowClosing(WindowEvent e) { ventana.dispose(); }
}