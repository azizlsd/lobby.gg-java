package org.example.service;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.example.model.Tournament;
import org.example.model.TournamentParticipation;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.util.List;

public class TournamentPdfExportService {

    public String exportTournamentsPdf(List<Tournament> tournaments, String title) {
        String fileName = "tournaments_" + System.currentTimeMillis() + ".pdf";
        File file = new File(fileName);
        try (PdfWriter writer = new PdfWriter(new FileOutputStream(file));
             PdfDocument pdf = new PdfDocument(writer);
             Document document = new Document(pdf)) {
            document.add(new Paragraph(title)
                    .setBold()
                    .setFontSize(20)
                    .setFontColor(ColorConstants.MAGENTA)
                    .setTextAlignment(TextAlignment.CENTER));
            document.add(new Paragraph("Lobby.GG tournaments export - " + LocalDate.now())
                    .setTextAlignment(TextAlignment.CENTER));
            document.add(new Paragraph("\n"));

            Table table = new Table(UnitValue.createPercentArray(new float[]{3, 2, 2, 2, 2}));
            table.setWidth(UnitValue.createPercentValue(100));
            addHeader(table, "Title");
            addHeader(table, "Game");
            addHeader(table, "Region");
            addHeader(table, "Players");
            addHeader(table, "Status");

            for (Tournament tournament : tournaments) {
                table.addCell(safe(tournament.getTitle()));
                table.addCell(safe(tournament.getGame()));
                table.addCell(safe(tournament.getRegion()));
                table.addCell(tournament.getCurrentPlayers() + "/" + tournament.getMaxPlayers());
                table.addCell(safe(tournament.getStatus()));
            }

            document.add(table);
            return file.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String exportParticipantsPdf(List<TournamentParticipation> participants, String title) {
        String fileName = "participants_" + System.currentTimeMillis() + ".pdf";
        File file = new File(fileName);
        try (PdfWriter writer = new PdfWriter(new FileOutputStream(file));
             PdfDocument pdf = new PdfDocument(writer);
             Document document = new Document(pdf)) {
            document.add(new Paragraph(title)
                    .setBold()
                    .setFontSize(20)
                    .setFontColor(ColorConstants.MAGENTA)
                    .setTextAlignment(TextAlignment.CENTER));
            document.add(new Paragraph("Lobby.GG participants export - " + LocalDate.now())
                    .setTextAlignment(TextAlignment.CENTER));
            document.add(new Paragraph("\n"));

            Table table = new Table(UnitValue.createPercentArray(new float[]{3, 3, 3, 3}));
            table.setWidth(UnitValue.createPercentValue(100));
            addHeader(table, "User");
            addHeader(table, "Email");
            addHeader(table, "Tournament");
            addHeader(table, "Date joined");

            for (TournamentParticipation participant : participants) {
                table.addCell(safe(participant.getDisplayName()));
                table.addCell(safe(participant.getEmail()));
                table.addCell(safe(participant.getTournamentTitle()));
                table.addCell(participant.getRegistrationDate() != null
                        ? participant.getRegistrationDate().toString().replace('T', ' ')
                        : "");
            }

            document.add(table);
            return file.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void addHeader(Table table, String text) {
        table.addHeaderCell(new Cell()
                .add(new Paragraph(text).setBold().setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(ColorConstants.MAGENTA));
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
