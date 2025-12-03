package com.example.sparql;

import org.apache.jena.query.QueryExecution;
import org.apache.jena.query.QueryExecutionFactory;
import org.apache.jena.query.QuerySolution;
import org.apache.jena.query.ResultSet;
import org.apache.jena.rdf.model.Model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JenaSparqlService implements SparqlService {

    private final Model model;

    private static final String EX_NS = "http://example.org/smallworld#";

    private static final String CLASS_MODEL = EX_NS + "Model";
    private static final String CLASS_ARTICLE = EX_NS + "Article";
    private static final String CLASS_THING = EX_NS + "Thing";
    private static final String PROP_HAS_MODEL = EX_NS + "hasModel";
    private static final String PROP_NUMERIC_VAL = EX_NS + "numericValue";
    private static final String RESOURCE_ARTICLE = EX_NS + "SmallWorldArticle";

    public JenaSparqlService(Model model) {
        this.model = model;
    }

    @Override
    public long countTriples() {
        String queryString = SparqlQueryTemplate.COUNT_TRIPLES.build();

        long result = 0L;
        try (QueryExecution qexec = QueryExecutionFactory.create(queryString, model)) {
            ResultSet rs = qexec.execSelect();
            if (rs.hasNext()) {
                result = rs.next().getLiteral("triplesCount").getLong();
            }
        }
        System.out.println("1) Кількість триплетів: " + result);
        return result;
    }

    @Override
    public String findAnyTitle() {
        String queryString = SparqlQueryTemplate.FIND_ANY_TITLE.build();

        String title = null;
        try (QueryExecution qexec = QueryExecutionFactory.create(queryString, model)) {
            ResultSet rs = qexec.execSelect();
            if (rs.hasNext()) {
                title = rs.next().get("title").toString();
            }
        }
        System.out.println("2) Один заголовок (dcterms:title): " + title);
        return title;
    }

    @Override
    public List<String> listAllModels() {
        String queryString = SparqlQueryTemplate
                .LIST_RESOURCES_OF_CLASS
                .build(CLASS_MODEL);

        List<String> result = new ArrayList<>();
        try (QueryExecution qexec = QueryExecutionFactory.create(queryString, model)) {
            ResultSet rs = qexec.execSelect();
            System.out.println("3) Ресурси класу ex:Model:");
            while (rs.hasNext()) {
                String uri = rs.next().get("resource").toString();
                result.add(uri);
                System.out.println("   " + uri);
            }
        }
        return result;
    }

    @Override
    public Map<String, List<String>> listHasModelForArticles() {
        String queryString = SparqlQueryTemplate
                .LIST_PROPERTY_FOR_CLASS
                .build(CLASS_ARTICLE, PROP_HAS_MODEL);

        Map<String, List<String>> result = new LinkedHashMap<>();
        try (QueryExecution qexec = QueryExecutionFactory.create(queryString, model)) {
            ResultSet rs = qexec.execSelect();
            System.out.println("4) Властивість ex:hasModel для всіх статей:");
            while (rs.hasNext()) {
                QuerySolution sol = rs.next();
                String article = sol.get("resource").toString();
                String modelUri = sol.get("value").toString();
                result.computeIfAbsent(article, k -> new ArrayList<>()).add(modelUri);
            }
        }

        for (Map.Entry<String, List<String>> e : result.entrySet()) {
            System.out.println("   " + e.getKey() + " -> " + e.getValue());
        }
        return result;
    }

    @Override
    public Map<String, String> listAllPropertiesOfArticle() {
        String queryString = SparqlQueryTemplate
                .LIST_ALL_PROPERTIES_OF_RESOURCE
                .build(RESOURCE_ARTICLE);

        Map<String, String> result = new LinkedHashMap<>();
        try (QueryExecution qexec = QueryExecutionFactory.create(queryString, model)) {
            ResultSet rs = qexec.execSelect();
            System.out.println("5) Усі властивості ex:SmallWorldArticle:");
            while (rs.hasNext()) {
                QuerySolution sol = rs.next();
                String p = sol.get("p").toString();
                String o = sol.get("o").toString();
                result.put(p, o);
                System.out.println("   " + p + " -> " + o);
            }
        }
        return result;
    }

    @Override
    public List<String> listSubclassesOfThing() {
        String queryString = SparqlQueryTemplate
                .LIST_SUBCLASSES_OF_CLASS
                .build(CLASS_THING);

        List<String> result = new ArrayList<>();
        try (QueryExecution qexec = QueryExecutionFactory.create(queryString, model)) {
            ResultSet rs = qexec.execSelect();
            System.out.println("6) Підкласи ex:Thing:");
            while (rs.hasNext()) {
                String uri = rs.next().get("sub").toString();
                result.add(uri);
                System.out.println("   " + uri);
            }
        }
        return result;
    }

    @Override
    public double averageMetricNumericValue() {
        String queryString = SparqlQueryTemplate
                .AVG_NUMERIC_PROPERTY
                .build(PROP_NUMERIC_VAL);

        double avg = Double.NaN;
        try (QueryExecution qexec = QueryExecutionFactory.create(queryString, model)) {
            ResultSet rs = qexec.execSelect();
            if (rs.hasNext()) {
                avg = rs.next().getLiteral("avgVal").getDouble();
            }
        }
        System.out.println("7) Середнє ex:numericValue: " + avg);
        return avg;
    }

    @Override
    public Model constructArticleModelMetricGraph() {
        String queryString = SparqlQueryTemplate
                .CONSTRUCT_ARTICLE_MODEL_METRIC
                .build(EX_NS);

        try (QueryExecution qexec = QueryExecutionFactory.create(queryString, model)) {
            Model constructed = qexec.execConstruct();
            System.out.println("8) CONSTRUCT-підграф (Article–Model–Metric):");
            constructed.write(System.out, "TURTLE");
            System.out.println();
            return constructed;
        }
    }

    @Override
    public boolean askAnyArticleHasModel() {
        String queryString = SparqlQueryTemplate
                .ASK_ANY_RESOURCE_OF_CLASS_WITH_PROPERTY
                .build(CLASS_ARTICLE, PROP_HAS_MODEL);

        boolean answer;
        try (QueryExecution qexec = QueryExecutionFactory.create(queryString, model)) {
            answer = qexec.execAsk();
        }
        System.out.println("9) ASK: чи є Article з ex:hasModel? " + answer);
        return answer;
    }

    @Override
    public Model describeSmallWorldArticle() {
        String queryString = SparqlQueryTemplate
                .DESCRIBE_RESOURCE
                .build(RESOURCE_ARTICLE);

        try (QueryExecution qexec = QueryExecutionFactory.create(queryString, model)) {
            Model described = qexec.execDescribe();
            System.out.println("10) DESCRIBE ex:SmallWorldArticle:");
            described.write(System.out, "TURTLE");
            System.out.println();
            return described;
        }
    }
}
