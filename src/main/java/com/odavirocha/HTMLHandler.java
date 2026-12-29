package com.odavirocha;

import com.odavirocha.model.Article;
import org.jsoup.Jsoup;

import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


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
        Pattern articlePattern = Pattern.compile("^Art\\.\\s*(\\d+(?:\\.\\d{3})*)(?:[º°o])?(?:\\s*-\\s*([A-Z]))?", Pattern.CASE_INSENSITIVE);

        StringBuilder articleContent = new StringBuilder();
        String currentArticle = null;

        Elements paragraphs = document.select("p");
        for (Element paragraph : paragraphs) {
            if (!paragraph.hasText()) continue; // remove linhas em branco

            String text = paragraph.text().replace("\u00A0", " ").strip();

            Matcher matcher = articlePattern.matcher(text);

            if (matcher.find()) {
                if (currentArticle != null) saveArticle(currentArticle, articleContent.toString());

                currentArticle = matcher.group(1).replace(".", "");

                if (matcher.group(2) != null) currentArticle += "-" + matcher.group(2).toLowerCase(Locale.ROOT);

                articleContent.setLength(0);
            }

            if (currentArticle != null) articleContent.append(text).append("\n");
        }

        if (currentArticle != null) {
            saveArticle(currentArticle, articleContent.toString());
        }
    }

    private void saveArticle(String article, String content) {
        System.out.println(article);
        System.out.println(content.stripTrailing());
        System.out.println();
    }
}
