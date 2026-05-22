package es.Studium;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ModificacionParque extends WindowAdapter implements ActionListener 
{
    Frame ventana = new Frame("Modificar Parque");
    Choice choIds = new Choice();
    TextField txtPrecio = new TextField(15);
    Choice choOrganismos = new Choice();
    Button btnModificar = new Button("Modificar");
    
    Dialog dlgMsj = new Dialog(ventana, "Aviso", true);
    Label lblMsj = new Label("");
    Button btnOk = new Button("Aceptar");

    public ModificacionParque() 
    {
        ventana.setLayout(new FlowLayout());
        ventana.setSize(300, 250);
        ventana.addWindowListener(this);

        rellenarIds();
        rellenarOrganismos();

        ventana.add(new Label("Seleccione ID Parque:"));
        ventana.add(choIds);
        ventana.add(new Label("Nuevo Precio:"));
        ventana.add(txtPrecio);
        ventana.add(new Label("Nuevo Organismo:"));
        ventana.add(choOrganismos);
        ventana.add(btnModificar);

        dlgMsj.setLayout(new FlowLayout());
        dlgMsj.setSize(200, 100);
        dlgMsj.add(lblMsj);
        dlgMsj.add(btnOk);

        btnModificar.addActionListener(this);
        btnOk.addActionListener(this);

        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }

    private void rellenarIds() 
    {
        try {
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
            ResultSet rs = con.createStatement().executeQuery("SELECT idParque FROM parques");
            choIds.removeAll();
            while (rs.next()) choIds.add(rs.getString("idParque"));
            con.close();
        } catch (SQLException ex) {}
    }

    private void rellenarOrganismos() 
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
        if (e.getSource().equals(btnModificar)) 
        {
            try {
                Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
                
                PreparedStatement psIdOrg = con.prepareStatement("SELECT idOrganismo FROM organismos WHERE nombreOrganismo = ?");
                psIdOrg.setString(1, choOrganismos.getSelectedItem());
                ResultSet rs = psIdOrg.executeQuery();
                rs.next();
                int idOrg = rs.getInt("idOrganismo");

                PreparedStatement psUp = con.prepareStatement("UPDATE parques SET precioEntrada = ?, idOrganismoFK = ? WHERE idParque = ?");
                psUp.setDouble(1, Double.parseDouble(txtPrecio.getText()));
                psUp.setInt(2, idOrg);
                psUp.setInt(3, Integer.parseInt(choIds.getSelectedItem()));
                
                FicheroLog.registrarMovimiento("Modificación realidada: " + psUp);
                psUp.executeUpdate();
                con.close();
                lblMsj.setText("Modificado correctamente");
            } catch (SQLException ex) {
            	FicheroLog.registrarMovimiento("Error al modificar la tabla Parques");
                lblMsj.setText("Error en la base de datos");
            } catch (NumberFormatException nfe) {
            	FicheroLog.registrarMovimiento("Error: Precio incorrecto");
                lblMsj.setText("Precio incorrecto");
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