package es.Studium;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.io.File;
import java.io.IOException;
// Imports iText 7
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;

public class ConsultaVisitante extends WindowAdapter implements ActionListener 
{
    Frame ventana = new Frame("Consulta Visitantes");
    TextArea txtConsulta = new TextArea();
    Button btnPdf = new Button("Exportar a PDF");
    Dialog dlgMsj = new Dialog(ventana, "Aviso", true);
    Label lblMsj = new Label("");
    Button btnOk = new Button("Aceptar");

    public static final String DESTINO = "FicherosPDF/ConsultaVisitantes.pdf";

    public ConsultaVisitante() 
    {
        ventana.setLayout(new FlowLayout());
        ventana.setSize(450, 400);
        ventana.addWindowListener(this);
        txtConsulta.setEditable(false);
        ventana.add(txtConsulta);
        ventana.add(btnPdf);
        
        dlgMsj.setLayout(new FlowLayout());
        dlgMsj.setSize(250, 120);
        dlgMsj.add(lblMsj); 
        dlgMsj.add(btnOk);
        
        btnPdf.addActionListener(this);
        btnOk.addActionListener(this);
        
        rellenarTextArea(); 
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }

    void rellenarTextArea() 
    {
        try {
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM visitantes");
            txtConsulta.setText("ID\tNombre Visitante\n");
            txtConsulta.append("========================================\n");
            while (rs.next()) {
                txtConsulta.append(rs.getInt("idVisitante") + "\t" + rs.getString("nombreVisitante") + "\n");
            }
            con.close();
        } catch (SQLException ex) {}
    }

    public void actionPerformed(ActionEvent e) 
    {
        if (e.getSource().equals(btnPdf)) 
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

            document.add(new Paragraph("LISTADO DE VISITANTES"));

            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/PracticaSegundo", "usuario_practica", "1234");
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM visitantes");
            
            while (rs.next()) 
            {
                String fila = rs.getInt("idVisitante") + " - " + rs.getString("nombreVisitante");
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