package com.ejemplo.veterinaria.config;

import com.ejemplo.veterinaria.model.Especie;
import com.ejemplo.veterinaria.repository.EspecieRepository;
import org.springframework.format.Formatter;
import org.springframework.stereotype.Component;
import java.util.Locale;

@Component
public class EspecieFormatter implements Formatter<Especie> {

    private final EspecieRepository repositorio;

    public EspecieFormatter(EspecieRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Especie parse(String id, Locale locale) {
        if (id == null || id.isBlank()) return null;
        return repositorio.findById(Long.valueOf(id)).orElse(null);
    }

    @Override
    public String print(Especie especie, Locale locale) {
        return especie.getId() == null ? "" : especie.getId().toString();
    }
}
