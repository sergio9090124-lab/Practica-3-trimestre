package es.Studium;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class BajaVisita extends WindowAdapter implements ActionListener 
{
    Frame ventana = new Frame("Eliminar Visita");
    Choice choVisitas = new Choice();
    Button btnBorrar = new Button("Borrar Visita");
    Dialog dlgConfirmar = new Dialog(ventana, "Confirmar", true);
    Label lblPregunta = new Label("¿Seguro que desea eliminar esta visita?");
    Button btnSi = new Button("Si");
    Button btnNo = new Button("No");
    Dialog dlgMensaje = new Dialog(ventana, "Aviso", true);
    Label lblResultado = new Label("");
    Button btnOk = new Button("Aceptar");

    public BajaVisita() 
    {
        ventana.setLayout(new FlowLayout());
        ventana.setSize(450, 200);
        ventana.addWindowListener(this);
        rellenarChoice();
        ventana.add(new Label("Selecciona Visita:"));
        ventana.add(choVisitas);
        ventana.add(btnBorrar);
        dlgConfirmar.setLayout(new FlowLayout());
        dlgConfirmar.setSize(300, 100);
        dlgConfirmar.add(lblPregunta); dlgConfirmar.add(btnSi); dlgConfirmar.add(btnNo);
        dlgMensaje.setLayout(new FlowLayout());
        dlgMensaje.setSize(200, 100);
        dlgMensaje.add(lblResultado); dlgMensaje.add(btnOk);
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
            ResultSet rs = con.createStatement().executeQuery("SELECT vi.idVisita, v.nombreVisitante, vi.fechaVisita FROM visitas vi JOIN visitantes v ON vi.idVisitanteFK = v.idVisitante");
            choVisitas.removeAll();
            while (rs.next()) choVisitas.add(rs.getInt("idVisita") + " - " + rs.getString("nombreVisitante") + " - " + rs.getString("fechaVisita"));
            con.close();
        } catch (SQLException ex) {}
    }

    public void actionPerformed(ActionEvent e) 
    {
        if (e.getSource().equals(btnBorrar)) 
        {
            if (choVisitas.getSelectedItem() != null) dlgConfirmar.setVisible(true);
        }
        else if (e.getSource().equals(btnSi)) 
        {
            dlgConfirmar.setVisible(false);
            String id = choVisitas.getSelectedItem().split(" - ")[0];
            try {
                Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
                PreparedStatement ps = con.prepareStatement("DELETE FROM visitas WHERE idVisita = ?");
                ps.setInt(1, Integer.parseInt(id));
                ps.executeUpdate();
                con.close();
                rellenarChoice();
                lblResultado.setText("Visita eliminada");
                FicheroLog.registrarMovimiento("Baja realizada: " + ps);
            } catch (SQLException ex) {
                lblResultado.setText("Error al borrar");
            }
            dlgMensaje.setVisible(true);
        }
        else if (e.getSource().equals(btnNo)) dlgConfirmar.setVisible(false);
        else if (e.getSource().equals(btnOk)) 
        {
            dlgMensaje.setVisible(false);
            ventana.dispose();
        }
    }

    public void windowClosing(WindowEvent e) { ventana.dispose(); }
}