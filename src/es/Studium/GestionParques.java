package es.Studium;

import java.awt.*;
import java.awt.event.*;

public class GestionParques extends WindowAdapter implements ActionListener 
{
    Frame ventana = new Frame("Gestión de Parques");
    Button btnAlta = new Button("Alta");
    Button btnBaja = new Button("Baja");
    Button btnConsulta = new Button("Consulta");
    Button btnVolver = new Button("Volver");
    Button btnModificar = new Button("Modificar");

    public GestionParques(String usuario) 
    {
        ventana.setLayout(new FlowLayout());
        ventana.setSize(200, 250);
        ventana.addWindowListener(this);

        ventana.add(btnAlta);
        ventana.add(btnBaja);
        ventana.add(btnConsulta);
        ventana.add(btnVolver);
        ventana.add(btnModificar);

        if (!usuario.equalsIgnoreCase("admin")) 
        {
            btnBaja.setEnabled(false);
            btnConsulta.setEnabled(false);
            btnModificar.setEnabled(false);
        }

        btnAlta.addActionListener(this);
        btnVolver.addActionListener(this);
        btnConsulta.addActionListener(this);
        btnBaja.addActionListener(this);
        btnModificar.addActionListener(this);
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
            new AltaParque();
        }
        if (e.getSource().equals(btnConsulta)) 
        {
            new ConsultaParques();
        }
        if(e.getSource().equals(btnBaja))
        {
            new BajaParque();
        }
        if(e.getSource().equals(btnModificar))
        {
            new ModificacionParque();
        }
    }

    public void windowClosing(WindowEvent e) 
    {
        ventana.dispose(); 
    }
}