package com.rag.assistant.ingestion;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PdfExtractorTest {
    @TempDir Path tempDir;

    @Test
    void extractsPageTextWithoutLosingOriginalPageNumbers() throws Exception {
        Path pdf=tempDir.resolve("forty-one-pages.pdf");
        try(PDDocument document=new PDDocument()) {
            for(int pageNumber=1;pageNumber<=41;pageNumber++) {
                PDPage page=new PDPage();
                document.addPage(page);
                try(PDPageContentStream stream=new PDPageContentStream(document,page)) {
                    stream.beginText();
                    stream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA),12);
                    stream.newLineAtOffset(50,700);
                    stream.showText("Content from page "+pageNumber);
                    stream.endText();
                }
            }
            document.save(pdf.toFile());
        }

        List<PageText> pages=new PdfExtractor().extract(pdf);

        assertEquals(41,pages.size());
        assertEquals(1,pages.get(0).pageNumber());
        assertTrue(pages.get(0).text().contains("Content from page 1"));
        assertEquals(41,pages.get(40).pageNumber());
        assertTrue(pages.get(40).text().contains("Content from page 41"));
    }
}
