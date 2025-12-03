package com.example.sparql;

public enum SparqlQueryTemplate {
    COUNT_TRIPLES("""
            SELECT (COUNT(*) AS ?triplesCount)
            WHERE {
              ?s ?p ?o .
            }
            """),

    FIND_ANY_TITLE("""
            PREFIX dcterms: <http://purl.org/dc/terms/>
            SELECT ?title
            WHERE {
              ?s dcterms:title ?title .
            }
            LIMIT 1
            """),

    LIST_RESOURCES_OF_CLASS("""
            PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#>
            SELECT ?resource
            WHERE {
              ?resource rdf:type <%s> .
            }
            """),

    LIST_PROPERTY_FOR_CLASS("""
            PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#>
            SELECT ?resource ?value
            WHERE {
              ?resource rdf:type <%s> .
              ?resource <%s> ?value .
            }
            """),

    LIST_ALL_PROPERTIES_OF_RESOURCE("""
            SELECT ?p ?o
            WHERE {
              <%s> ?p ?o .
            }
            """),

    LIST_SUBCLASSES_OF_CLASS("""
            PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
            SELECT ?sub
            WHERE {
              ?sub rdfs:subClassOf <%s> .
            }
            """),

    AVG_NUMERIC_PROPERTY("""
            SELECT (AVG(?val) AS ?avgVal)
            WHERE {
              ?resource <%s> ?val .
            }
            """),

    CONSTRUCT_ARTICLE_MODEL_METRIC("""
            PREFIX dcterms: <http://purl.org/dc/terms/>
            PREFIX ex: <%s>
            CONSTRUCT {
              ?article dcterms:title ?title .
              ?article ex:hasModel ?model .
              ?article ex:hasMetric ?metric .
            }
            WHERE {
              ?article a ex:Article .
              ?article dcterms:title ?title .
              OPTIONAL { ?article ex:hasModel ?model . }
              OPTIONAL { ?article ex:hasMetric ?metric . }
            }
            """),

    ASK_ANY_RESOURCE_OF_CLASS_WITH_PROPERTY("""
            PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#>
            ASK WHERE {
              ?resource rdf:type <%s> .
              ?resource <%s> ?value .
            }
            """),

    DESCRIBE_RESOURCE("""
            DESCRIBE <%s>
            """);


    private final String template;

    SparqlQueryTemplate(String template) {
        this.template = template;
    }

    public String build(Object... args) {
        if (args == null || args.length == 0) {
            return template;
        }
        return template.formatted(args);
    }
}