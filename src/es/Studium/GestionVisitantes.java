package es.Studium;

import java.awt.*;
import java.awt.event.*;

public class GestionVisitantes extends WindowAdapter implements ActionListener 
{
    Frame ventana = new Frame("Gestión de Visitantes");
    Button btnAlta = new Button("Alta de Visitante");
    Button btnBaja = new Button("Baja de Visitante");
    Button btnModificacion = new Button("Modificación de Visitante");
    Button btnConsulta = new Button("Listado de Visitantes");
    Button btnVolver = new Button("Volver");

    public GestionVisitantes(String usuario) 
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
            new AltaVisitante();
        }
        if (e.getSource().equals(btnBaja)) 
        {
            new BajaVisitante();
        }
        if (e.getSource().equals(btnModificacion)) 
        {
            new ModificacionVisitante();
        }
        if (e.getSource().equals(btnConsulta)) 
        {
            new ConsultaVisitante();
        }
    }

    public void windowClosing(WindowEvent e) 
    {
        ventana.dispose(); 
    }
}