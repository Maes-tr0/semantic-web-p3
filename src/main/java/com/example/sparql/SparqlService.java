package com.example.sparql;

import org.apache.jena.rdf.model.Model;

import java.util.List;
import java.util.Map;

public interface SparqlService {

    long countTriples();

    String findAnyTitle();

    List<String> listAllModels();

    Map<String, List<String>> listHasModelForArticles();

    Map<String, String> listAllPropertiesOfArticle();

    List<String> listSubclassesOfThing();

    double averageMetricNumericValue();

    Model constructArticleModelMetricGraph();

    boolean askAnyArticleHasModel();

    Model describeSmallWorldArticle();
}
