package es.Studium;

import java.awt.*;
import java.awt.event.*;

public class GestionVisitas extends WindowAdapter implements ActionListener 
{
    Frame ventana = new Frame("Gestión de Visitas");
    Button btnAlta = new Button("Registrar Visita");
    Button btnBaja = new Button("Baja de Visita");
    Button btnModificacion = new Button("Modificar Visita");
    Button btnConsulta = new Button("Historial de Visitas");
    Button btnVolver = new Button("Volver");

    public GestionVisitas(String usuario) 
    {
        ventana.setLayout(new FlowLayout());
        ventana.setSize(250, 240);
        ventana.addWindowListener(this);

        ventana.add(btnAlta);
        ventana.add(btnBaja);
        ventana.add(btnModificacion);
        ventana.add(btnConsulta);
        ventana.add(btnVolver);
        
        if (!usuario.equalsIgnoreCase("admin")) 
        {
            btnBaja.setEnabled(false);
            btnConsulta.setEnabled(false);
            btnModificacion.setEnabled(false);
        }

        btnAlta.addActionListener(this);
        btnBaja.addActionListener(this);
        btnModificacion.addActionListener(this);
        btnConsulta.addActionListener(this);
        btnVolver.addActionListener(this);

        ventana.setResizable(false);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }

    public void actionPerformed(ActionEvent e) 
    {
        if (e.getSource().equals(btnVolver)) 
        {
            ventana.dispose();
        }
        if (e.getSource().equals(btnAlta)) 
        {
            new AltaVisita();
        }
        if (e.getSource().equals(btnBaja)) 
        {
            new BajaVisita();
        }
        if (e.getSource().equals(btnModificacion)) 
        {
            new ModificacionVisita();
        }
        if (e.getSource().equals(btnConsulta)) 
        {
            new ConsultaVisita();
        }
    }

    public void windowClosing(WindowEvent e) { ventana.dispose(); }
}