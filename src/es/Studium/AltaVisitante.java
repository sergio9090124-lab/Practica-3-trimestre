package es.Studium;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AltaVisitante extends WindowAdapter implements ActionListener 
{
    Frame ventana = new Frame("Nuevo Visitante");
    TextField txtN = new TextField(20);
    TextField txtD = new TextField(10);
    Button btnG = new Button("Guardar");
    Dialog dlg = new Dialog(ventana, "Aviso", true);
    Label lbl = new Label("");
    Button btnOk = new Button("Aceptar");

    public AltaVisitante() 
    {
        ventana.setLayout(new FlowLayout());
        ventana.setSize(250, 200);
        ventana.addWindowListener(this);
        ventana.add(new Label("Nombre:")); ventana.add(txtN);
        ventana.add(new Label("DNI:")); ventana.add(txtD);
        ventana.add(btnG);
        dlg.setLayout(new FlowLayout());
        dlg.setSize(200, 100);
        dlg.add(lbl); dlg.add(btnOk);
        btnG.addActionListener(this);
        btnOk.addActionListener(this);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }

    public void actionPerformed(ActionEvent e) 
    {
        if (e.getSource().equals(btnG)) 
        {
            try {
                Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
                PreparedStatement ps = con.prepareStatement("INSERT INTO visitantes (nombreVisitante, dniVisitante) VALUES (?, ?)");
                ps.setString(1, txtN.getText());
                ps.setString(2, txtD.getText());
                ps.executeUpdate();
                FicheroLog.registrarMovimiento("Alta realizada: " + ps);
                lbl.setText("Visitante guardado");
                dlg.setVisible(true);
                FicheroLog.registrarMovimiento("Alta realizada en la tabla Visitantes");
                con.close();
            } catch (SQLException ex) {
            	FicheroLog.registrarMovimiento("Error al realizar alta en tabla Visitantes");
                lbl.setText("Error");
                dlg.setVisible(true);
            }
        }
        else if (e.getSource().equals(btnOk)) { dlg.setVisible(false); ventana.dispose(); }
    }

    public void windowClosing(WindowEvent e) { ventana.dispose(); }
}