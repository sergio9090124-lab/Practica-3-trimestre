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

public class ConsultaParques extends WindowAdapter implements ActionListener
{
    Frame ventana = new Frame("Listado de Parques");
    TextArea txtLista = new TextArea();
    Button btnExportar = new Button("Exportar PDF");
    
    Dialog dlgMsj = new Dialog(ventana, "Aviso", true);
    Label lblMsj = new Label("");
    Button btnOk = new Button("Aceptar");

    public static final String DESTINO = "FicherosPDF/ConsultaParques.pdf";

    public ConsultaParques() 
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
            String sql = "SELECT p.idParque, p.precioEntrada, o.nombreOrganismo FROM parques p INNER JOIN organismos o ON p.idOrganismoFK = o.idOrganismo";
            ResultSet rs = con.createStatement().executeQuery(sql);
            
            txtLista.setText("ID - PRECIO - ORGANISMO\n");
            txtLista.append("--------------------------------------------------\n");
            
            while (rs.next()) 
            {
                txtLista.append(rs.getInt("idParque") + " - " + rs.getDouble("precioEntrada") + "€ - " + rs.getString("nombreOrganismo") + "\n");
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

            document.add(new Paragraph("LISTADO DE PARQUES"));

            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
            String sql = "SELECT p.idParque, p.precioEntrada, o.nombreOrganismo FROM parques p INNER JOIN organismos o ON p.idOrganismoFK = o.idOrganismo";
            ResultSet rs = con.createStatement().executeQuery(sql);
            
            while (rs.next()) 
            {
                String fila = rs.getInt("idParque") + " - " + rs.getDouble("precioEntrada") + "€ - " + rs.getString("nombreOrganismo");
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