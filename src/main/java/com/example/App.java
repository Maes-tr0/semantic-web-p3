package com.example;

import com.example.rdf.ClasspathRdfModelProvider;
import com.example.rdf.RdfModelProvider;
import com.example.sparql.JenaSparqlService;
import com.example.sparql.SparqlService;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.riot.Lang;

public class App {
    public static void main(String[] args) {

        RdfModelProvider provider =
                new ClasspathRdfModelProvider("smallworld.ttl", Lang.TURTLE);
        Model model = provider.loadModel();
        System.out.println("=== RDF-модель завантажено з smallworld.ttl ===\n");

        SparqlService service = new JenaSparqlService(model);

        System.out.println("=== 1) Обчислюємо загальну кількість триплетів ===");
        service.countTriples();
        System.out.println();

        System.out.println("=== 2) Знаходимо будь-який заголовок (dcterms:title) ===");
        service.findAnyTitle();
        System.out.println();

        System.out.println("=== 3) Виводимо всі ресурси класу ex:Model ===");
        service.listAllModels();
        System.out.println();

        System.out.println("=== 4) Виводимо ex:hasModel для всіх ресурсів класу ex:Article ===");
        service.listHasModelForArticles();
        System.out.println();

        System.out.println("=== 5) Перелічуємо всі властивості ресурсу ex:SmallWorldArticle ===");
        service.listAllPropertiesOfArticle();
        System.out.println();

        System.out.println("=== 6) Виводимо всі підкласи базового класу ex:Thing ===");
        service.listSubclassesOfThing();
        System.out.println();

        System.out.println("=== 7) Обчислюємо середнє значення властивості ex:numericValue ===");
        service.averageMetricNumericValue();
        System.out.println();

        System.out.println("=== 8) Виконуємо CONSTRUCT-запит (Article–Model–Metric підграф) ===");
        service.constructArticleModelMetricGraph();
        System.out.println();

        System.out.println("=== 9) Виконуємо ASK-запит: чи є стаття з ex:hasModel ===");
        service.askAnyArticleHasModel();
        System.out.println();

        System.out.println("=== 10) Виконуємо DESCRIBE для ресурсу ex:SmallWorldArticle ===");
        service.describeSmallWorldArticle();
        System.out.println();

        System.out.println("=== Виконання всіх SPARQL-запитів завершено ===");
    }
}
