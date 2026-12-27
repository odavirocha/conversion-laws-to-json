package com.odavirocha;

import com.odavirocha.model.Article;
import org.jsoup.Jsoup;

import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;


class HTMLHandler {

    public void extract() {
        try {
            Document document = getDocument();
            extractArticle(document);
        } catch (IOException ex) {
            System.out.println("Erro ao ler o arquivo.");
            return;
        }

    }

    private Document getDocument() throws IOException {
        Document document = Jsoup.connect("https://www.planalto.gov.br/ccivil_03/leis/l8245.htm").execute().charset("Windows-1252").parse();
        return cleanDocument(document);
    }

    private Document cleanDocument(Document document) {
        document.select("span[style*=line-through]").remove();
        document.select("strike").remove();
        return document;
    }

    private void extractArticle(Document document) {
        Elements paragraphs = document.select("p");
        for (Element paragraph : paragraphs) {
            if (!paragraph.hasText()) continue; // remove linhas em branco

            String text = paragraph.text().replace("\u00A0", " ").strip();
            System.out.println(text);
        }

    }
}
