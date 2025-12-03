package com.example.rdf;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.riot.Lang;
import org.apache.jena.riot.RDFDataMgr;

import java.io.InputStream;

public class ClasspathRdfModelProvider implements RdfModelProvider {

    private final String resourcePath;
    private final Lang rdfLang;


    public ClasspathRdfModelProvider(String resourcePath, Lang rdfLang) {
        this.resourcePath = resourcePath;
        this.rdfLang = rdfLang;
    }

    @Override
    public Model loadModel() {
        Model model = ModelFactory.createDefaultModel();

        InputStream in = getClass().getClassLoader().getResourceAsStream(resourcePath);
        if (in == null) {
            throw new IllegalStateException("Не знайдено ресурс: " + resourcePath);
        }

        RDFDataMgr.read(model, in, null, rdfLang);
        return model;
    }
}
