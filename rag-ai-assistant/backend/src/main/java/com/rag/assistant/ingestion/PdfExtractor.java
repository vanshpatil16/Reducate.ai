package com.rag.assistant.ingestion;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Component
public class PdfExtractor {
    public List<PageText> extract(Path path) throws Exception {
        try (PDDocument document = Loader.loadPDF(path.toFile())) {
            if (document.isEncrypted()) throw new IllegalArgumentException("Password-protected PDF is not supported");
            List<PageText> pages = new ArrayList<>();
            PDFTextStripper stripper = new PDFTextStripper();
            for (int i=1;i<=document.getNumberOfPages();i++) {
                stripper.setStartPage(i);
                stripper.setEndPage(i);
                String text = normalize(stripper.getText(document));
                pages.add(new PageText(i,text));
            }
            return pages;
        }
    }
    private String normalize(String text) {
        if (text == null) return "";
        return text.replace("\r\n","\n").replaceAll("[\\t ]+"," ")
            .replaceAll("\\n{3,}","\n\n").trim();
    }
}
