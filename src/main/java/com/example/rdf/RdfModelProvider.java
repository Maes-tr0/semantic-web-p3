package com.example.rdf;

import org.apache.jena.rdf.model.Model;

public interface RdfModelProvider {
    Model loadModel();
}
