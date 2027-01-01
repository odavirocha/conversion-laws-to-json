package com.odavirocha;

import com.fasterxml.jackson.databind.json.JsonMapper;
import com.odavirocha.model.Article;
import org.jsoup.Jsoup;

import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


class HTMLHandler {

    private final Path outputPath = Path.of("articles");
    private final JsonMapper jsonMapper = new JsonMapper();

    public void extract() {
        try {
            Document document = getDocument();
            Files.createDirectories(outputPath);
            extractArticle(document);
        } catch (IOException ex) {
            System.out.println("Erro ao ler o arquivo.");
        }

    }

    private Document getDocument() throws IOException {
        Document document = Jsoup.connect("https://www.planalto.gov.br/ccivil_03/leis/l8245.htm").execute().charset("Windows-1252").parse();
        return cleanDocument(document);
    }

    private Document cleanDocument(Document document) {
        document.select("span[style*=line-through]").remove();
        document.select("strike").remove();
        document.select("p[align*=center]").remove();

        for (Element paragraph : document.select("p")) {
            if (paragraph.text().contains("VETADO")) {
                paragraph.remove();
            }

        }

        return document;
    }

    private void extractArticle(Document document) {
        Pattern articlePattern = Pattern.compile("^Art\\.\\s*(\\d+(?:\\.\\d{3})*)(?:[º°o])?(?:-([A-Z])\\b)?", Pattern.CASE_INSENSITIVE);
        StringBuilder articleContent = new StringBuilder();
        String currentArticle = null;

        Elements paragraphs = document.select("p");
        for (Element paragraph : paragraphs) {
            if (!paragraph.hasText()) continue; // remove linhas em branco

            String text = paragraph.text().replace("\u00A0", " ").strip();
            Matcher matcher = articlePattern.matcher(text);

            if (text.startsWith("Brasília,")) break; // remove o rodapé

            if (matcher.find()) {
                if (currentArticle != null) saveArticle(currentArticle, articleContent.toString());

                // Pula artigos vetados
                if (text.contains("(Vetado)")) {
                    currentArticle = null;
                    articleContent.setLength(0);
                    continue;
                }

                currentArticle = matcher.group(1).replace(".", "");

                if (matcher.group(2) != null) {
                    currentArticle += "-" + matcher.group(2).toLowerCase(Locale.ROOT);
                }

                articleContent.setLength(0);
            }

            if (currentArticle != null) articleContent.append(text).append("\n");
        }

        if (currentArticle != null) saveArticle(currentArticle, articleContent.toString());
    }

    private void saveArticle(String articleId, String content) {
        try {
            File output = outputPath.resolve("lei-8245-1991-art-"+ articleId +".json").toFile();
            Article article = new Article(articleId, content);
            jsonMapper.writerWithDefaultPrettyPrinter().writeValue(output, article);
        } catch (IOException ex) {
            System.out.printf("Erro ao salvar o artigo nº%s%n", articleId);
            System.out.println(ex.getMessage());
        }
    }
}
