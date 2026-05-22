package es.Studium;

import java.awt.Button;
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

public class Login extends WindowAdapter implements ActionListener
{
	Frame ventana = new Frame("Login");
	Label lblNombre = new Label("Nombre:");
	TextField txtNombre = new TextField(30);
	Label lblConstrasena = new Label("Contraseña:");
	TextField txtContrasena = new TextField(30);
	Button btnAceptar = new Button("Aceptar");
	Button btnLimpiar = new Button("Limpiar");

	String driver = "com.mysql.cj.jdbc.Driver";
	String url = "jdbc:mysql://localhost:3306/PracticaSegundo";
	String login = "root";
	String password = "Sergio9090";

	Connection connection = null;
	
	PreparedStatement statement = null;
	ResultSet rs = null;

	public Login()
	{
		ventana.setLayout(new FlowLayout());

		ventana.setSize(350, 200);
		ventana.addWindowListener(this);
		btnAceptar.addActionListener(this);
		btnLimpiar.addActionListener(this);
		
		txtContrasena.setEchoChar('*');
		
		ventana.setResizable(false);
		ventana.setLocationRelativeTo(null);

		ventana.add(lblNombre);
		ventana.add(txtNombre);
		ventana.add(lblConstrasena);
		ventana.add(txtContrasena);
		ventana.add(btnLimpiar);
		ventana.add(btnAceptar);

		ventana.setVisible(true);
	}

	public static void main(String[] args)
	{
		new Login();
	}

	@Override
	public void windowClosing(WindowEvent e)
	{
		System.exit(0);
	}

	public void actionPerformed(ActionEvent e) 
	{
		if(e.getSource().equals(btnLimpiar))
		{
			txtNombre.setText("");
			txtContrasena.setText("");
		}
		else if(e.getSource().equals(btnAceptar))
		{
			validarLogin();
		}
		FicheroLog.usuario = txtNombre.getText();
		
		FicheroLog.registrarMovimiento("Inicio de sesión completado");
	}

	private void validarLogin()
	{
		try
		{
			// Cargar los drivers
			Class.forName(driver);

			// Establecer la conexión
			connection = DriverManager.getConnection(url, login, password);
			System.out.println("Conexión establecida");

			// SQL para buscar al usuario (SELECT)
			String sentencia = "SELECT * FROM usuarios WHERE nombreUsuario = ? AND contrasenaUsuario = ?";
			
			statement = connection.prepareStatement(sentencia);
			
			// Metemos los datos de los TextField en los "?"
			statement.setString(1, txtNombre.getText());
			statement.setString(2, txtContrasena.getText());

			// Ejecutamos la consulta
			rs = statement.executeQuery();

			// Si encuentra el registro
			if(rs.next())
			{
				System.out.println("Login correcto");

				String usuarioLogueado = txtNombre.getText();
	
				new MenuPrincipal(usuarioLogueado);
				
				ventana.dispose();
			}
			else
			{
				System.err.println("Usuario o contraseña incorrectos");
			}
		}
		catch(ClassNotFoundException cnfe)
		{
			System.err.println("Error de driver");
		}
		catch(SQLException se)
		{
			System.err.println("Error de conexión: " + se.getMessage());
		}
		finally
		{
			try
			{
				if(rs != null) rs.close();
				if(statement != null) statement.close();
				if(connection != null) connection.close();
			}
			catch(SQLException e)
			{
				System.err.println("Error al cerrar conexión");
			}
			System.out.println("Fin del programa");
		}
	}
}