package es.Studium;

import java.awt.Button;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class GestionOrganismos extends WindowAdapter implements ActionListener 
{
    Frame ventana = new Frame("Gestión de Organismos");
    Button btnAlta = new Button("Alta de Organismo");
    Button btnConsulta = new Button("Listado de Organismos");
    Button btnVolver = new Button("Volver");
    Button btnBaja = new Button("Baja de organismos");
    Button btnModificacion = new Button("Modificación de organismos");

    public GestionOrganismos(String usuario) 
    {
        ventana.setLayout(new FlowLayout());
        ventana.setSize(300, 200);
        ventana.addWindowListener(this);

        ventana.add(btnAlta);
        ventana.add(btnConsulta);
        ventana.add(btnVolver);
        ventana.add(btnBaja);
        ventana.add(btnModificacion);
        
        if (!usuario.equalsIgnoreCase("admin")) 
        {
            btnBaja.setEnabled(false);
            btnConsulta.setEnabled(false);
            btnModificacion.setEnabled(false);
        }

        btnAlta.addActionListener(this);
        btnConsulta.addActionListener(this);
        btnVolver.addActionListener(this);
        btnBaja.addActionListener(this);
        btnModificacion.addActionListener(this);

        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) 
    {
        if (e.getSource().equals(btnVolver)) 
        {
            ventana.dispose();
        }
        if (e.getSource().equals(btnAlta)) 
        {
            new AltaOrganismo();
        }
        if (e.getSource().equals(btnConsulta)) 
        {
            new ConsultaOrganismos();
        }
        if(e.getSource().equals(btnBaja))
        {
            new BajaOrganismo();
        }
        if(e.getSource().equals(btnModificacion))
        {
            new ModificacionOrganismo();
        }
    }

    public void windowClosing(WindowEvent e) 
    {
        ventana.dispose();
    }
}