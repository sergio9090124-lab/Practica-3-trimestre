package es.Studium;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ModificacionOrganismo extends WindowAdapter implements ActionListener, ItemListener 
{
    Frame ventana = new Frame("Modificar Organismo");
    Label lblElegir = new Label("Selecciona Organismo:");
    Choice choOrganismos = new Choice();
    TextField txtNombre = new TextField(20);
    TextField txtDesc = new TextField(20);
    Button btnGuardar = new Button("Guardar Cambios");
    Dialog dlg = new Dialog(ventana, "Aviso", true);
    Label lblMsj = new Label("");
    Button btnOk = new Button("Aceptar");

    public ModificacionOrganismo() 
    {
        ventana.setLayout(new FlowLayout());
        ventana.setSize(300, 300);
        ventana.addWindowListener(this);
        rellenarChoice();
        ventana.add(lblElegir); ventana.add(choOrganismos);
        ventana.add(new Label("Nuevo Nombre:")); ventana.add(txtNombre);
        ventana.add(new Label("Nueva Descripción:")); ventana.add(txtDesc);
        ventana.add(btnGuardar);
        dlg.setLayout(new FlowLayout());
        dlg.setSize(200, 100);
        dlg.add(lblMsj); dlg.add(btnOk);
        choOrganismos.addItemListener(this);
        btnGuardar.addActionListener(this);
        btnOk.addActionListener(this);
        cargarDatosOrganismo();
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }

    void rellenarChoice() 
    {
        try {
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
            ResultSet rs = con.createStatement().executeQuery("SELECT nombreOrganismo FROM organismos");
            choOrganismos.removeAll();
            while (rs.next()) choOrganismos.add(rs.getString("nombreOrganismo"));
            con.close();
        } catch (SQLException ex) {}
    }

    void cargarDatosOrganismo() 
    {
        if (choOrganismos.getSelectedItem() == null) return;
        try {
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
            PreparedStatement ps = con.prepareStatement("SELECT * FROM organismos WHERE nombreOrganismo = ?");
            ps.setString(1, choOrganismos.getSelectedItem());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                txtNombre.setText(rs.getString("nombreOrganismo"));
                txtDesc.setText(rs.getString("descripcionOrganismo"));
            }
            con.close();
        } catch (SQLException ex) {}
    }

    public void itemStateChanged(ItemEvent e) { cargarDatosOrganismo(); }

    public void actionPerformed(ActionEvent e) 
    {
        if (e.getSource().equals(btnGuardar)) 
        {
            try {
                Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
                PreparedStatement ps = con.prepareStatement("UPDATE organismos SET nombreOrganismo = ?, descripcionOrganismo = ? WHERE nombreOrganismo = ?");
                ps.setString(1, txtNombre.getText());
                ps.setString(2, txtDesc.getText());
                ps.setString(3, choOrganismos.getSelectedItem());
                ps.executeUpdate();
                FicheroLog.registrarMovimiento("Modificación exitosa: " + ps);
                lblMsj.setText("Modificado con éxito");
                dlg.setVisible(true);
                con.close();
            } catch (SQLException ex) {
            	FicheroLog.registrarMovimiento("Error al modificar la tabla Organismos");
                lblMsj.setText("Error");
                dlg.setVisible(true);
            }
        }
        else if (e.getSource().equals(btnOk)) { dlg.setVisible(false); ventana.dispose(); }
    }

    public void windowClosing(WindowEvent e) { ventana.dispose(); }
}