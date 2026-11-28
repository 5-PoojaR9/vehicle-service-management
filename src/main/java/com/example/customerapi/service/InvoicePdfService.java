package com.example.customerapi.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import com.example.customerapi.model.ServiceRecord;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;

import jakarta.servlet.http.HttpServletResponse;

/** Builds the invoice PDF from the invoice_pdf.html Thymeleaf template. */
@Service
public class InvoicePdfService {

    @Autowired
    private TemplateEngine templateEngine;

    public byte[] generateInvoice(ServiceRecord record) throws IOException {
        Context context = new Context();
        context.setVariable("record", record);
        context.setVariable("invoiceNumber", invoiceNumber(record));
        context.setVariable("issuedOn", LocalDate.now());
        String html = templateEngine.process("invoice_pdf", context);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.toStream(out);
            builder.run();
            return out.toByteArray();
        }
    }

    /** Sends the invoice PDF to the browser as a file download. */
    public void sendAsDownload(ServiceRecord record, HttpServletResponse response) throws IOException {
        byte[] pdf = generateInvoice(record);
        response.setContentType(MediaType.APPLICATION_PDF_VALUE);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                .filename(invoiceNumber(record) + ".pdf").build().toString());
        response.setContentLength(pdf.length);
        response.getOutputStream().write(pdf);
    }

    public static String invoiceNumber(ServiceRecord record) {
        return String.format("INV-%06d", record.getId());
    }
}
