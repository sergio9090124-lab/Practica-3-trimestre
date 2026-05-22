package es.Studium;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AltaParque extends WindowAdapter implements ActionListener 
{
    Frame ventana = new Frame("Nuevo Parque");
    Label lblPrecio = new Label("Precio:");
    TextField txtPrecio = new TextField(10);
    Choice choOrganismos = new Choice();
    Button btnGuardar = new Button("Guardar");
    Dialog dlg = new Dialog(ventana, "Aviso", true);
    Label lblMsj = new Label("");
    Button btnOk = new Button("Aceptar");

    public AltaParque() 
    {
        ventana.setLayout(new FlowLayout());
        ventana.setSize(300, 200);
        ventana.addWindowListener(this);
        rellenar();
        ventana.add(lblPrecio); ventana.add(txtPrecio);
        ventana.add(choOrganismos); ventana.add(btnGuardar);
        dlg.setLayout(new FlowLayout());
        dlg.setSize(200, 100);
        dlg.add(lblMsj); dlg.add(btnOk);
        btnGuardar.addActionListener(this);
        btnOk.addActionListener(this);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }

    private void rellenar() 
    {
        try {
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
            ResultSet rs = con.createStatement().executeQuery("SELECT nombreOrganismo FROM organismos");
            while (rs.next()) choOrganismos.add(rs.getString("nombreOrganismo"));
            con.close();
        } catch (SQLException ex) {}
    }

    public void actionPerformed(ActionEvent e) 
    {
        if (e.getSource().equals(btnGuardar))
        {
            try {
                Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
                PreparedStatement psID = con.prepareStatement("SELECT idOrganismo FROM organismos WHERE nombreOrganismo = ?");
                psID.setString(1, choOrganismos.getSelectedItem());
                ResultSet rs = psID.executeQuery();
                rs.next();
                int id = rs.getInt("idOrganismo");
                PreparedStatement ps = con.prepareStatement("INSERT INTO parques (precioEntrada, idOrganismoFK) VALUES (?, ?)");
                ps.setDouble(1, Double.parseDouble(txtPrecio.getText()));
                ps.setInt(2, id);
                ps.executeUpdate();
                lblMsj.setText("Parque guardado");
                dlg.setVisible(true);
                FicheroLog.registrarMovimiento("Alta realizada: " + ps);
                con.close();
            } catch (SQLException ex) {
            	FicheroLog.registrarMovimiento("Error al realizar alta en tabla Parques");
                lblMsj.setText("Error");
                dlg.setVisible(true);
            }
        }
        else if (e.getSource().equals(btnOk)) { dlg.setVisible(false); ventana.dispose(); }
    }

    public void windowClosing(WindowEvent e) { ventana.dispose(); }
}