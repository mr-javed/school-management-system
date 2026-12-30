package com.school.backend.common.export;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PdfGeneratorService {

    private final QrCodeService qrCodeService;

    public byte[] generateDocumentPdf(
            String schoolName,
            String documentTitle,
            String documentNumber,
            String bodyText,
            Map<String, String> metadata,
            String qrVerificationUrl,
            String footerText) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 48, 48, 48, 48);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font schoolFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.DARK_GRAY);
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, new Color(30, 64, 175));
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 11, Color.BLACK);
            Font metaFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.DARK_GRAY);

            Paragraph header = new Paragraph(schoolName != null ? schoolName : "School ERP", schoolFont);
            header.setAlignment(Element.ALIGN_CENTER);
            doc.add(header);

            Paragraph title = new Paragraph(documentTitle, titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingBefore(6);
            title.setSpacingAfter(4);
            doc.add(title);

            if (documentNumber != null && !documentNumber.isBlank()) {
                Paragraph ref = new Paragraph("Ref No: " + documentNumber, metaFont);
                ref.setAlignment(Element.ALIGN_RIGHT);
                ref.setSpacingAfter(12);
                doc.add(ref);
            }

            if (metadata != null && !metadata.isEmpty()) {
                PdfPTable table = new PdfPTable(2);
                table.setWidthPercentage(100);
                table.setSpacingAfter(14);
                for (Map.Entry<String, String> entry : metadata.entrySet()) {
                    PdfPCell k = new PdfPCell(new Phrase(entry.getKey(), metaFont));
                    k.setBackgroundColor(new Color(241, 245, 249));
                    k.setPadding(6);
                    PdfPCell v = new PdfPCell(new Phrase(entry.getValue() != null ? entry.getValue() : "-", bodyFont));
                    v.setPadding(6);
                    table.addCell(k);
                    table.addCell(v);
                }
                doc.add(table);
            }

            if (bodyText != null && !bodyText.isBlank()) {
                Paragraph body = new Paragraph(bodyText, bodyFont);
                body.setLeading(18);
                body.setSpacingAfter(20);
                doc.add(body);
            }

            if (qrVerificationUrl != null && !qrVerificationUrl.isBlank()) {
                byte[] qrPng = qrCodeService.generatePng(qrVerificationUrl, 120, 120);
                Image qrImg = Image.getInstance(qrPng);
                qrImg.scaleToFit(90, 90);
                qrImg.setAlignment(Element.ALIGN_RIGHT);
                doc.add(qrImg);

                Paragraph qrCaption = new Paragraph(
                        "Scan QR to verify authenticity",
                        FontFactory.getFont(FontFactory.HELVETICA, 8, Color.GRAY));
                qrCaption.setAlignment(Element.ALIGN_RIGHT);
                doc.add(qrCaption);
            }

            if (footerText != null && !footerText.isBlank()) {
                Paragraph footer = new Paragraph(footerText, metaFont);
                footer.setSpacingBefore(24);
                doc.add(footer);
            }

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate PDF document", e);
        }
    }

    public byte[] generateTablePdf(String title, List<String> headers, List<List<String>> rows) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4.rotate(), 32, 32, 32, 32);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15, Color.BLACK);
            Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);

            Paragraph heading = new Paragraph(title, titleFont);
            heading.setSpacingAfter(12);
            doc.add(heading);

            PdfPTable table = new PdfPTable(headers.size());
            table.setWidthPercentage(100);
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headFont));
                cell.setBackgroundColor(new Color(30, 41, 59));
                cell.setPadding(6);
                table.addCell(cell);
            }
            for (List<String> row : rows) {
                for (String val : row) {
                    PdfPCell cell = new PdfPCell(new Phrase(val != null ? val : "", cellFont));
                    cell.setPadding(5);
                    table.addCell(cell);
                }
            }
            doc.add(table);
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate table PDF", e);
        }
    }
}