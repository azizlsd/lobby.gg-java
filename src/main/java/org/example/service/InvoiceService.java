package org.example.service;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

import org.example.model.Produit;
import org.example.model.User;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;

public class InvoiceService {

    public String generateInvoice(User user, List<Produit> items, double total) {
        String fileName = "facture_" + System.currentTimeMillis() + ".pdf";
        File file = new File(fileName);
        try {
            PdfWriter writer = new PdfWriter(new FileOutputStream(file));
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            document.add(new Paragraph("LOBBY.GG - FACTURE").setBold().setFontSize(20));
            document.add(new Paragraph("Client: " + user.getNom()));
            document.add(new Paragraph("Email: " + user.getEmail()));
            document.add(new Paragraph("Date: " + java.time.LocalDate.now()));
            document.add(new Paragraph("\n"));

            Table table = new Table(UnitValue.createPointArray(new float[]{300f, 100f}));
            table.addHeaderCell("Produit");
            table.addHeaderCell("Prix");

            for (Produit p : items) {
                table.addCell(p.getName());
                table.addCell(String.format("%.2f DT", p.getPrice()));
            }

            document.add(table);
            document.add(new Paragraph("\n"));
            document.add(new Paragraph("TOTAL PAYÉ: " + String.format("%.2f DT", total)).setBold());

            document.close();
            return file.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
