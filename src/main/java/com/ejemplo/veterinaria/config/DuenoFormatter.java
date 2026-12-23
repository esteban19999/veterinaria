package com.ejemplo.veterinaria.config;

import com.ejemplo.veterinaria.model.Dueno;
import com.ejemplo.veterinaria.repository.DuenoRepository;
import org.springframework.format.Formatter;
import org.springframework.stereotype.Component;
import java.util.Locale;

@Component
public class DuenoFormatter implements Formatter<Dueno> {

    private final DuenoRepository repositorio;

    public DuenoFormatter(DuenoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Dueno parse(String id, Locale locale) {
        if (id == null || id.isBlank()) return null;
        return repositorio.findById(Long.valueOf(id)).orElse(null);
    }

    @Override
    public String print(Dueno dueno, Locale locale) {
        return dueno.getId() == null ? "" : dueno.getId().toString();
    }
}
