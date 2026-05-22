package es.Studium;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.io.File;
import java.io.IOException;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;

public class ConsultaVisita extends WindowAdapter implements ActionListener
{
    Frame ventana = new Frame("Listado de Visitas");
    TextArea txtLista = new TextArea();
    Button btnExportar = new Button("Exportar PDF");
    
    Dialog dlgMsj = new Dialog(ventana, "Aviso", true);
    Label lblMsj = new Label("");
    Button btnOk = new Button("Aceptar");

    public static final String DESTINO = "FicherosPDF/ConsultaVisitas.pdf";

    public ConsultaVisita() 
    {
        ventana.setLayout(new FlowLayout());
        ventana.setSize(450, 400);
        ventana.addWindowListener(this);
        
        dlgMsj.setLayout(new FlowLayout());
        dlgMsj.setSize(250, 120);
        dlgMsj.add(lblMsj);
        dlgMsj.add(btnOk);
        btnOk.addActionListener(this);

        cargarDatos();
        
        ventana.add(txtLista);
        ventana.add(btnExportar);
        btnExportar.addActionListener(this);
        
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }

    private void cargarDatos()
    {
        try {
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
            String sql = "SELECT v.fechaVisita, p.precioEntrada FROM visitas v INNER JOIN parques p ON v.idParqueFK = p.idParque";
            ResultSet rs = con.createStatement().executeQuery(sql);
            
            txtLista.setText("FECHA - PRECIO PARQUE\n");
            txtLista.append("--------------------------------------------------\n");
            
            while (rs.next()) 
            {
                txtLista.append(rs.getString("fechaVisita") + " - " + rs.getDouble("precioEntrada") + "€\n");
            }
            con.close();
        } catch (SQLException ex) {}
    }

    public void actionPerformed(ActionEvent e) 
    {
        if (e.getSource().equals(btnExportar)) 
        {
            generarPdf(DESTINO);
        }
        else if (e.getSource().equals(btnOk))
        {
            dlgMsj.setVisible(false);
        }
    }

    public void generarPdf(String dest) 
    {
        try 
        {
            PdfWriter writer = new PdfWriter(dest);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            document.add(new Paragraph("LISTADO DE VISITAS"));

            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
            String sql = "SELECT v.fechaVisita, p.precioEntrada FROM visitas v INNER JOIN parques p ON v.idParqueFK = p.idParque";
            ResultSet rs = con.createStatement().executeQuery(sql);
            
            while (rs.next()) 
            {
                String fila = rs.getString("fechaVisita") + " - " + rs.getDouble("precioEntrada") + "€";
                document.add(new Paragraph(fila));
            }

            document.close();
            pdf.close();
            writer.close();
            con.close();

            File fichero = new File(dest);
            Desktop.getDesktop().open(fichero);
            
            lblMsj.setText("PDF Guardado y Abierto");
        } 
        catch (IOException | SQLException ioe) 
        {
            lblMsj.setText("Error");
        }
        dlgMsj.setVisible(true);
    }

    public void windowClosing(WindowEvent e) { ventana.dispose(); }
}