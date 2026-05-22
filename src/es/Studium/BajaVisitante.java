package es.Studium;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class BajaVisitante extends WindowAdapter implements ActionListener 
{
    Frame ventana = new Frame("Eliminar Visitante");
    Choice choVisitantes = new Choice();
    Button btnBorrar = new Button("Borrar");
    Dialog dlgConf = new Dialog(ventana, "Confirmar", true);
    Button btnSi = new Button("Si");
    Button btnNo = new Button("No");
    Dialog dlgMsj = new Dialog(ventana, "Resultado", true);
    Label lblMsj = new Label("");
    Button btnOk = new Button("Aceptar");

    public BajaVisitante() 
    {
        ventana.setLayout(new FlowLayout());
        ventana.setSize(300, 180);
        ventana.addWindowListener(this);
        rellenarChoice();
        ventana.add(new Label("Visitante:"));
        ventana.add(choVisitantes);
        ventana.add(btnBorrar);
        dlgConf.setLayout(new FlowLayout());
        dlgConf.setSize(250, 100);
        dlgConf.add(new Label("¿Seguro que desea borrarlo?")); dlgConf.add(btnSi); dlgConf.add(btnNo);
        dlgMsj.setLayout(new FlowLayout());
        dlgMsj.setSize(200, 100);
        dlgMsj.add(lblMsj); dlgMsj.add(btnOk);
        btnBorrar.addActionListener(this);
        btnSi.addActionListener(this);
        btnNo.addActionListener(this);
        btnOk.addActionListener(this);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }

    void rellenarChoice() 
    {
        try {
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
            ResultSet rs = con.createStatement().executeQuery("SELECT nombreVisitante FROM visitantes");
            choVisitantes.removeAll();
            while (rs.next()) choVisitantes.add(rs.getString("nombreVisitante"));
            con.close();
        } catch (SQLException ex) {}
    }

    public void actionPerformed(ActionEvent e) 
    {
        if (e.getSource().equals(btnBorrar)) 
        {
            if (choVisitantes.getSelectedItem() != null) dlgConf.setVisible(true);
        }
        else if (e.getSource().equals(btnSi)) 
        {
            dlgConf.setVisible(false);
            try {
                Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
                PreparedStatement ps = con.prepareStatement("DELETE FROM visitantes WHERE nombreVisitante = ?");
                ps.setString(1, choVisitantes.getSelectedItem());
                ps.executeUpdate();
                con.close();
                rellenarChoice();
                lblMsj.setText("Borrado con éxito");
                FicheroLog.registrarMovimiento("Baja realizada: " + ps);
            } catch (SQLException ex) {
                lblMsj.setText("Error: Tiene visitas");
            }
            dlgMsj.setVisible(true);
        }
        else if (e.getSource().equals(btnNo)) dlgConf.setVisible(false);
        else if (e.getSource().equals(btnOk)) 
        {
            dlgMsj.setVisible(false);
            ventana.dispose();
        }
    }

    public void windowClosing(WindowEvent e) { ventana.dispose(); }
}