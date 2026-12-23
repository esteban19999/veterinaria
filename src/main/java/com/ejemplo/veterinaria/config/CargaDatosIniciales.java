package com.ejemplo.veterinaria.config;

import com.ejemplo.veterinaria.model.Consulta;
import com.ejemplo.veterinaria.model.Dueno;
import com.ejemplo.veterinaria.model.Especie;
import com.ejemplo.veterinaria.model.Mascota;
import com.ejemplo.veterinaria.repository.DuenoRepository;
import com.ejemplo.veterinaria.repository.EspecieRepository;
import com.ejemplo.veterinaria.repository.MascotaRepository;
import com.ejemplo.veterinaria.service.ConsultaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class CargaDatosIniciales implements CommandLineRunner {

    private final EspecieRepository especieRepositorio;
    private final MascotaRepository mascotaRepositorio;
    private final DuenoRepository duenoRepositorio;
    private final ConsultaService consultaService;

    @Value("${app.datos-iniciales:true}")
    private boolean cargarDatos;

    public CargaDatosIniciales(EspecieRepository especieRepositorio, MascotaRepository mascotaRepositorio,
                               DuenoRepository duenoRepositorio, ConsultaService consultaService) {
        this.especieRepositorio = especieRepositorio;
        this.mascotaRepositorio = mascotaRepositorio;
        this.duenoRepositorio = duenoRepositorio;
        this.consultaService = consultaService;
    }

    @Override
    public void run(String... args) {
        if (!cargarDatos || especieRepositorio.count() > 0) {
            return;
        }
        System.out.println(">>> Cargando datos iniciales...");

        Especie canino = especieRepositorio.save(especie("ESP-001", "Canino", "Perros domésticos de todas las razas", "Doméstico"));
        Especie felino = especieRepositorio.save(especie("ESP-002", "Felino", "Gatos domésticos y de interior", "Doméstico"));
        Especie ave = especieRepositorio.save(especie("ESP-003", "Ave", "Aves ornamentales y exóticas", "Exótico"));

        Mascota max = mascotaRepositorio.save(mascota("MSC-001", "Max", canino, "Golden Retriever", "28.50", 4));
        Mascota luna = mascotaRepositorio.save(mascota("MSC-002", "Luna", felino, "Siamés", "4.20", 2));
        Mascota rocky = mascotaRepositorio.save(mascota("MSC-003", "Rocky", canino, "Bulldog Francés", "12.80", 3));
        Mascota kiwi = mascotaRepositorio.save(mascota("MSC-004", "Kiwi", ave, "Periquito Australiano", "0.05", 1));

        Dueno ana = duenoRepositorio.save(dueno("1712345675", "Ana María", "Pérez Ruiz", "ana.perez@correo.com", "0987654321", "Av. Amazonas y Colón, Quito"));
        Dueno carlos = duenoRepositorio.save(dueno("1723456789", "Carlos Andrés", "Gómez Vera", "carlos.gomez@correo.com", "0991234567", "La Carolina, Quito"));
        Dueno lucia = duenoRepositorio.save(dueno("1709876543", "Lucía Fernanda", "Torres Mena", "lucia.torres@correo.com", "0976543210", "Cumbayá, Quito"));

        Consulta c1 = consultaService.guardar(consulta("001-001-000000001", LocalDate.now().minusDays(10), ana, "Tarjeta"));
        consultaService.agregarDetalle(c1.getId(), max.getId(), "Vacunación anual y desparasitación", new BigDecimal("35.00"));
        consultaService.agregarDetalle(c1.getId(), rocky.getId(), "Control dermatológico", new BigDecimal("25.00"));

        Consulta c2 = consultaService.guardar(consulta("001-001-000000002", LocalDate.now().minusDays(5), carlos, "Efectivo"));
        consultaService.agregarDetalle(c2.getId(), luna.getId(), "Limpieza dental y control general", new BigDecimal("45.50"));

        Consulta c3 = consultaService.guardar(consulta("001-001-000000003", LocalDate.now().minusDays(1), lucia, "Transferencia"));
        consultaService.agregarDetalle(c3.getId(), kiwi.getId(), "Corte de uñas y revisión de plumaje", new BigDecimal("18.00"));

        System.out.println(">>> Datos iniciales cargados correctamente.");
    }

    private Especie especie(String codigo, String nombre, String desc, String clasif) {
        Especie e = new Especie();
        e.setCodigo(codigo); e.setNombre(nombre); e.setDescripcion(desc); e.setClasificacion(clasif); e.setActivo(true);
        return e;
    }

    private Mascota mascota(String codigo, String nombre, Especie especie, String raza, String peso, int edad) {
        Mascota m = new Mascota();
        m.setCodigo(codigo); m.setNombre(nombre); m.setEspecie(especie); m.setRaza(raza);
        m.setPeso(new BigDecimal(peso)); m.setEdad(edad);
        return m;
    }

    private Dueno dueno(String cedula, String nombres, String apellidos, String email, String tel, String dir) {
        Dueno d = new Dueno();
        d.setCedula(cedula); d.setNombres(nombres); d.setApellidos(apellidos);
        d.setEmail(email); d.setTelefono(tel); d.setDireccion(dir);
        return d;
    }

    private Consulta consulta(String factura, LocalDate fecha, Dueno dueno, String pago) {
        Consulta c = new Consulta();
        c.setNumeroFactura(factura); c.setFecha(fecha); c.setDueno(dueno); c.setMetodoPago(pago);
        return c;
    }
}
