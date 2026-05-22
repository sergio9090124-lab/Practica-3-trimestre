package es.Studium;

import java.awt.Button;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

public class MenuPrincipal extends WindowAdapter implements ActionListener 
{
	Frame ventana = new Frame("Menú Principal");
	Button btnParques = new Button("Parques");
	Button btnOrganismos = new Button("Organismos");
	Button btnVisitantes = new Button("Visitantes");
	Button btnVisitas = new Button("Visitas");
	Button btnSalir = new Button("Salir");
	Button btnAyuda = new Button("Ayuda");
	
	String rol;

	public MenuPrincipal(String rolRecibido) 
	{
		this.rol = rolRecibido;
		
		ventana.setLayout(new FlowLayout());
		ventana.setSize(350, 150);
		ventana.addWindowListener(this);
		ventana.setResizable(false);
		ventana.setLocationRelativeTo(null);

		ventana.add(btnParques);
		ventana.add(btnOrganismos);
		ventana.add(btnVisitantes);
		ventana.add(btnVisitas);
		ventana.add(btnAyuda);
		ventana.add(btnSalir);

		btnParques.addActionListener(this);
		btnOrganismos.addActionListener(this);
		btnVisitantes.addActionListener(this);
		btnVisitas.addActionListener(this);
		btnSalir.addActionListener(this);
		btnAyuda.addActionListener(this);

		if (rol.equalsIgnoreCase("admin")) 
		{
			ventana.setTitle("Menú (Admin)");
		} 
		else 
		{
			ventana.setTitle("Menú (Básico)");
		}

		ventana.setVisible(true);
	}

	public void actionPerformed(ActionEvent e) 
	{
		if (e.getSource().equals(btnSalir)) 
		{
			System.exit(0);
		}
		if (e.getSource().equals(btnParques)) 
		{
			new GestionParques(rol);
		}
		if (e.getSource().equals(btnOrganismos)) 
		{
			new GestionOrganismos(rol);
		}
		if (e.getSource().equals(btnVisitas))
		{
			new GestionVisitas(rol);
		}
		if (e.getSource().equals(btnVisitantes))
		{
			new GestionVisitantes(rol);
		}
		if (e.getSource().equals(btnAyuda))
		{
			try
			{
				Runtime.getRuntime().exec("hh.exe Primero.chm");
			}
			catch (IOException e1)
			{
				e1.printStackTrace();
			}
			
		}
	}
	public void windowClosing(WindowEvent e) 
	{
		System.exit(0);
	}
}