package com.manh.writer;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.manh.model.Customer;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class PdfCustomerWriter implements ItemWriter<Customer> {

    private final String outputPath;

    public PdfCustomerWriter(String outputPath) {
        this.outputPath = outputPath;
    }

//    @Override
//    public void write(List<? extends Customer> customers) throws Exception {
//        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
//        String fileName = outputPath + "/customer-report-" + timestamp + ".pdf";
//
//        PdfWriter writer = new PdfWriter(fileName);
//        PdfDocument pdfDoc = new PdfDocument(writer);
//        Document doc = new Document(pdfDoc);
//
//        doc.add(new Paragraph("Customer Report"));
//        for (Customer c : customers) {
//            doc.add(new Paragraph(c.toString()));
//        }
//
//        doc.close();
//    }

    @Override
    public void write(Chunk<? extends Customer> customers) throws Exception {
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String fileName = outputPath + "/customer-report-" + timestamp + ".pdf";

        PdfWriter writer = new PdfWriter(fileName);
        PdfDocument pdfDoc = new PdfDocument(writer);
        Document doc = new Document(pdfDoc);

        doc.add(new Paragraph("Customer Report"));
        for (Customer c : customers) {
            doc.add(new Paragraph(c.toString()));
        }

        doc.close();
    }
}

