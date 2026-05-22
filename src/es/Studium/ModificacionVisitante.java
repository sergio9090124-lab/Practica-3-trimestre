package es.Studium;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ModificacionVisitante extends WindowAdapter implements ActionListener, ItemListener 
{
    Frame ventana = new Frame("Modificar Visitante");
    Choice choVisitantes = new Choice();
    TextField txtNombre = new TextField(20);
    TextField txtDni = new TextField(10);
    Button btnGuardar = new Button("Guardar Cambios");
    Dialog dlg = new Dialog(ventana, "Aviso", true);
    Label lblMsj = new Label("");
    Button btnOk = new Button("Aceptar");

    public ModificacionVisitante() 
    {
        ventana.setLayout(new FlowLayout());
        ventana.setSize(300, 300);
        ventana.addWindowListener(this);
        rellenarChoice();
        ventana.add(new Label("Visitante:")); ventana.add(choVisitantes);
        ventana.add(new Label("Nombre:")); ventana.add(txtNombre);
        ventana.add(new Label("DNI:")); ventana.add(txtDni);
        ventana.add(btnGuardar);
        dlg.setLayout(new FlowLayout());
        dlg.setSize(200, 100);
        dlg.add(lblMsj); dlg.add(btnOk);
        choVisitantes.addItemListener(this);
        btnGuardar.addActionListener(this);
        btnOk.addActionListener(this);
        cargarDatosVisitante();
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

    void cargarDatosVisitante() 
    {
        if (choVisitantes.getSelectedItem() == null) return;
        try {
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
            PreparedStatement ps = con.prepareStatement("SELECT * FROM visitantes WHERE nombreVisitante = ?");
            ps.setString(1, choVisitantes.getSelectedItem());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                txtNombre.setText(rs.getString("nombreVisitante"));
                txtDni.setText(rs.getString("dniVisitante"));
            }
            con.close();
        } catch (SQLException ex) {}
    }

    public void itemStateChanged(ItemEvent e) { cargarDatosVisitante(); }

    public void actionPerformed(ActionEvent e) 
    {
        if (e.getSource().equals(btnGuardar)) 
        {
            try {
                Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
                PreparedStatement ps = con.prepareStatement("UPDATE visitantes SET nombreVisitante = ?, dniVisitante = ? WHERE nombreVisitante = ?");
                ps.setString(1, txtNombre.getText());
                ps.setString(2, txtDni.getText());
                ps.setString(3, choVisitantes.getSelectedItem());
                ps.executeUpdate();
                
                FicheroLog.registrarMovimiento("Modificación realizada: " + ps);
                lblMsj.setText("Visitante modificado");
                dlg.setVisible(true);
                con.close();
            } catch (SQLException ex) {
            	FicheroLog.registrarMovimiento("Error al modificar la tabla Visitantes");
                lblMsj.setText("Error");
                dlg.setVisible(true);
            }
        }
        else if (e.getSource().equals(btnOk)) { dlg.setVisible(false); ventana.dispose(); }
    }

    public void windowClosing(WindowEvent e) { ventana.dispose(); }
}