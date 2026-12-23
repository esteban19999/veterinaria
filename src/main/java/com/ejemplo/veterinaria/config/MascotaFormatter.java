package com.ejemplo.veterinaria.config;

import com.ejemplo.veterinaria.model.Mascota;
import com.ejemplo.veterinaria.repository.MascotaRepository;
import org.springframework.format.Formatter;
import org.springframework.stereotype.Component;
import java.util.Locale;

@Component
public class MascotaFormatter implements Formatter<Mascota> {

    private final MascotaRepository repositorio;

    public MascotaFormatter(MascotaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Mascota parse(String id, Locale locale) {
        if (id == null || id.isBlank()) return null;
        return repositorio.findById(Long.valueOf(id)).orElse(null);
    }

    @Override
    public String print(Mascota mascota, Locale locale) {
        return mascota.getId() == null ? "" : mascota.getId().toString();
    }
}
