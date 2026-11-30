package br.pucminas.matriculas.service;

import org.springframework.boot.CommandLineRunner;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

@Service
public class DadosIniciaisService implements CommandLineRunner {

    private final MongoTemplate mongo;

    public DadosIniciaisService(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    @Override
    public void run(String... args) {
    }
}
