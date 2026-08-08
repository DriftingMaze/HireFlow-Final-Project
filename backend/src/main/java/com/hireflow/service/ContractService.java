package com.hireflow.service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.hireflow.entities.Milestone;
import com.hireflow.entities.Project;
import com.hireflow.exceptions.ApiException;
import com.hireflow.exceptions.ResourceNotFoundException;
import com.hireflow.repository.ProjectRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

@Service
public class ContractService {

    @Autowired
    private ProjectRepository projectRepository;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    public byte[] generateContractPdf(Long currentUserId, Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found."));

        boolean isParty = project.getClient() != null && project.getClient().getId().equals(currentUserId)
                || project.getFreelancer() != null && project.getFreelancer().getId().equals(currentUserId);
        if (!isParty) {
            throw new ApiException("Only the client or assigned freelancer can generate this contract.", HttpStatus.FORBIDDEN);
        }
        if (project.getFreelancer() == null) {
            throw new ApiException("A freelancer must be assigned to the project before generating a contract.");
        }

        try {
            Document document = new Document(PageSize.A4, 50, 50, 50, 50);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Font headingFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10);
            Font smallFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8);

            Paragraph title = new Paragraph("Freelance Services Agreement", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            document.add(new Paragraph("This Agreement is made between:", bodyFont));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Client: " + project.getClient().getFullName()
                    + "  (" + project.getClient().getEmail() + ")", bodyFont));
            document.add(new Paragraph("Freelancer: " + project.getFreelancer().getFullName()
                    + "  (" + project.getFreelancer().getEmail() + ")", bodyFont));
            document.add(new Paragraph(" "));

            document.add(new Paragraph("1. Project Scope", headingFont));
            document.add(new Paragraph(project.getTitle(), bodyFont));
            document.add(new Paragraph(project.getDescription(), bodyFont));
            document.add(new Paragraph(" "));

            document.add(new Paragraph("2. Total Contract Value", headingFont));
            document.add(new Paragraph("INR " + project.getBudget().toPlainString(), bodyFont));
            document.add(new Paragraph(" "));

            document.add(new Paragraph("3. Milestone & Payment Schedule", headingFont));
            PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(100);
            table.setSpacingBefore(8);
            addHeaderCell(table, "Milestone", headingFont);
            addHeaderCell(table, "Amount (INR)", headingFont);
            addHeaderCell(table, "Due Date", headingFont);

            for (Milestone m : project.getMilestones()) {
                table.addCell(new Phrase(m.getTitle(), bodyFont));
                table.addCell(new Phrase(m.getAmount().toPlainString(), bodyFont));
                table.addCell(new Phrase(m.getDueDate() != null ? m.getDueDate().format(DATE_FMT) : "-", bodyFont));
            }
            document.add(table);
            document.add(new Paragraph(" "));

            document.add(new Paragraph("4. Terms & Conditions", headingFont));
            document.add(new Paragraph(
                    "a) Payment for each milestone is held in escrow via the HireFlow platform and released to the "
                            + "Freelancer upon Client approval of the corresponding deliverable.", bodyFont));
            document.add(new Paragraph(
                    "b) Either party may raise a dispute over a delivered milestone through the platform's Dispute "
                            + "Center; disputes are resolved by HireFlow administrators.", bodyFont));
            document.add(new Paragraph(
                    "c) Material changes to the agreed scope should be documented as a new or amended milestone "
                            + "rather than informal agreement outside the platform.", bodyFont));
            document.add(new Paragraph(
                    "d) This document is generated for reference purposes based on the project data recorded on "
                            + "HireFlow at the time of generation and does not itself constitute legal advice.", bodyFont));
            document.add(new Paragraph(" "));

            Paragraph footer = new Paragraph("Generated by HireFlow on "
                    + java.time.LocalDate.now().format(DATE_FMT), smallFont);
            document.add(footer);

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new ApiException("Failed to generate contract PDF.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private void addHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new java.awt.Color(230, 230, 230));
        table.addCell(cell);
    }
}
