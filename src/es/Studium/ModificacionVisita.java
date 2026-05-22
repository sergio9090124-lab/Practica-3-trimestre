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
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;

public class ModificacionVisita extends WindowAdapter implements ActionListener 
{
    Frame ventana = new Frame("Modificar Visita");
    Choice choVisitas = new Choice();
    TextField txtFecha = new TextField(20);
    Choice choVisitantes = new Choice();
    Choice choParques = new Choice();
    Button btnModificar = new Button("Modificar");
    
    Dialog dlgMsj = new Dialog(ventana, "Aviso", true);
    Label lblMsj = new Label("");
    Button btnOk = new Button("Aceptar");
    
    String fechaParaBD = "";

    public ModificacionVisita() 
    {
        ventana.setLayout(new FlowLayout());
        ventana.setSize(350, 350);
        ventana.addWindowListener(this);

        rellenarVisitas();
        rellenarVisitantes();
        rellenarParques();

        ventana.add(new Label("Seleccione Visita (ID - Fecha):"));
        ventana.add(choVisitas);
        ventana.add(new Label("Nueva Fecha (dd/MM/yyyy):"));
        ventana.add(txtFecha);
        ventana.add(new Label("Nuevo Visitante:"));
        ventana.add(choVisitantes);
        ventana.add(new Label("Nuevo Parque (ID):"));
        ventana.add(choParques);
        ventana.add(btnModificar);

        dlgMsj.setLayout(new FlowLayout());
        dlgMsj.setSize(200, 100);
        dlgMsj.add(lblMsj);
        dlgMsj.add(btnOk);

        btnModificar.addActionListener(this);
        btnOk.addActionListener(this);
        
        choVisitas.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                cargarDatosVisita();
            }
        });

        cargarDatosVisita();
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
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    void rellenarVisitas() 
    {
        try {
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
            ResultSet rs = con.createStatement().executeQuery("SELECT idVisita, fechaVisita FROM visitas");
            choVisitas.removeAll();
            while (rs.next()) choVisitas.add(rs.getInt("idVisita") + " - " + rs.getString("fechaVisita"));
            con.close();
        } catch (SQLException ex) {}
    }

    void rellenarVisitantes() 
    {
        try {
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
            ResultSet rs = con.createStatement().executeQuery("SELECT nombreVisitante FROM visitantes");
            choVisitantes.removeAll();
            while (rs.next()) choVisitantes.add(rs.getString("nombreVisitante"));
            con.close();
        } catch (SQLException ex) {}
    }

    void rellenarParques() 
    {
        try {
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
            ResultSet rs = con.createStatement().executeQuery("SELECT idParque FROM parques");
            choParques.removeAll();
            while (rs.next()) 
            {
                choParques.add(String.valueOf(rs.getInt("idParque")));
            }
            con.close();
        } catch (SQLException ex) {}
    }

    void cargarDatosVisita() 
    {
        try {
            String id = choVisitas.getSelectedItem().split(" - ")[0];
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
            PreparedStatement ps = con.prepareStatement("SELECT fechaVisita FROM visitas WHERE idVisita = ?");
            ps.setInt(1, Integer.parseInt(id));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String fechaBD = rs.getString("fechaVisita");
                SimpleDateFormat sdfEntrada = new SimpleDateFormat("yyyy-MM-dd");
                SimpleDateFormat sdfSalida = new SimpleDateFormat("dd/MM/yyyy");
                txtFecha.setText(sdfSalida.format(sdfEntrada.parse(fechaBD)));
            }
            con.close();
        } catch (Exception ex) {}
    }

    public void actionPerformed(ActionEvent e) 
    {
        if (e.getSource().equals(btnModificar)) 
        {
            convertirFecha(); 
            try {
                Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
                
                PreparedStatement psV = con.prepareStatement("SELECT idVisitante FROM visitantes WHERE nombreVisitante = ?");
                psV.setString(1, choVisitantes.getSelectedItem());
                ResultSet rsV = psV.executeQuery();
                int idVisitante = 0;
                if(rsV.next()) idVisitante = rsV.getInt("idVisitante");

                int idParque = Integer.parseInt(choParques.getSelectedItem());

                String idVisita = choVisitas.getSelectedItem().split(" - ")[0];
                String sqlUpdate = "UPDATE visitas SET fechaVisita = ?, idVisitanteFK = ?, idParqueFK = ? WHERE idVisita = ?";
                PreparedStatement psUp = con.prepareStatement(sqlUpdate);
                
                psUp.setString(1, fechaParaBD); 
                psUp.setInt(2, idVisitante);
                psUp.setInt(3, idParque); 
                psUp.setInt(4, Integer.parseInt(idVisita));
                
                psUp.executeUpdate();
                
                FicheroLog.registrarMovimiento("Modificación realizada en la tabla Visitas");
                
                con.close();
                lblMsj.setText("Visita modificada");
                rellenarVisitas();
            } catch (SQLException ex) {
                FicheroLog.registrarMovimiento("Error al modificar la tabla Visitas");
                lblMsj.setText("Error al modificar");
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