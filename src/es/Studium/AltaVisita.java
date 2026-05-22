package es.Studium;
import java.awt.Button;
import java.awt.Choice;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Label;
import java.awt.TextField;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;

public class AltaVisita extends WindowAdapter implements ActionListener 
{
    Frame ventana = new Frame("Nueva Visita");
    Choice choV = new Choice();
    Choice choP = new Choice();
    Label lblFecha = new Label("Fecha (dd/MM/yyyy)");
    TextField txtFecha = new TextField(10); 
    Button btnGuardar = new Button("Guardar");
    Dialog dlg = new Dialog(ventana, "Aviso", true);
    Label lbl = new Label("");
    Button btnOk = new Button("Aceptar");
    String fechaParaBD = "";

    public AltaVisita() 
    {
        ventana.setLayout(new FlowLayout());
        ventana.setSize(300, 200);
        ventana.addWindowListener(this);
        rellenar();
        ventana.add(choV); ventana.add(choP); ventana.add(lblFecha); ventana.add(txtFecha); ventana.add(btnGuardar);
        dlg.setLayout(new FlowLayout());
        dlg.setSize(200, 100);
        dlg.add(lbl); dlg.add(btnOk);
        btnGuardar.addActionListener(this);
        btnOk.addActionListener(this);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }
    
    private void convertirFecha()
    {
    	java.util.Date utilDate;
    	try
    	{
    	SimpleDateFormat sdfEntrada = new SimpleDateFormat("dd/MM/yyyy");
    	utilDate = sdfEntrada.parse(txtFecha.getText());

    	SimpleDateFormat sdfSalida = new SimpleDateFormat("yyyy-MM-dd");
    	fechaParaBD = sdfSalida.format(utilDate);
    	} catch (ParseException e)
    	{
    	// TODO Auto-generated catch block
    	e.printStackTrace();
    	}
    }

    void rellenar() 
    {
        try {
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
            ResultSet rsV = con.createStatement().executeQuery("SELECT nombreVisitante FROM visitantes");
            while(rsV.next()) choV.add(rsV.getString("nombreVisitante"));
            ResultSet rsP = con.createStatement().executeQuery("SELECT idParque FROM parques");
            while(rsP.next()) choP.add(String.valueOf(rsP.getInt("idParque")));
            con.close();
        } catch (SQLException e) {}
    }

    public void actionPerformed(ActionEvent e) 
    {
        if (e.getSource().equals(btnGuardar)) 
        {
        	
        	convertirFecha();
        	
            try {
                Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
                PreparedStatement psV = con.prepareStatement("SELECT idVisitante FROM visitantes WHERE nombreVisitante = ?");
                psV.setString(1, choV.getSelectedItem());
                ResultSet rs = psV.executeQuery(); rs.next();
                int idV = rs.getInt("idVisitante");
                PreparedStatement ps = con.prepareStatement("INSERT INTO visitas (fechaVisita, idVisitanteFK, idParqueFK) VALUES (?, ?, ?)");
                
                ps.setString(1, fechaParaBD); 
                ps.setInt(2, idV);
                ps.setInt(3, Integer.parseInt(choP.getSelectedItem()));
                ps.executeUpdate();
                FicheroLog.registrarMovimiento("Alta realizada: " + ps);
                lbl.setText("Visita registrada");
                dlg.setVisible(true);
                FicheroLog.registrarMovimiento("Alta realizada en la tabla Visitas");
                con.close();
            } catch (SQLException ex) {
            	FicheroLog.registrarMovimiento("Error al realizar alta en tabla Visitas");
                lbl.setText("Error");
                dlg.setVisible(true);
            }
        }
        else if (e.getSource().equals(btnOk)) { dlg.setVisible(false); ventana.dispose(); }
    }

    public void windowClosing(WindowEvent e) { ventana.dispose(); }
}