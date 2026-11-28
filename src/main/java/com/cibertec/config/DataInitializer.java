package com.cibertec.config;

import com.cibertec.entity.*;
import com.cibertec.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(UsuarioRepository usuarioRepo,
                                   CategoriaRepository categoriaRepo,
                                   ProductoRepository productoRepo,
                                   LoteVencimientoRepository loteRepo,
                                   MovimientoRepository movimientoRepo) {
        return args -> {
            if (usuarioRepo.count() > 0) {
                return;
            }

            Usuario admin = new Usuario();
            admin.setNombre("Aarón Dávalos");
            admin.setUsername("admin");
            admin.setPassword("admin123");
            admin.setRol("ADMINISTRADOR");
            admin = usuarioRepo.save(admin);

            Usuario repo = new Usuario();
            repo.setNombre("Carlos Mendoza");
            repo.setUsername("reponedor");
            repo.setPassword("repo123");
            repo.setRol("REPONEDOR");
            repo = usuarioRepo.save(repo);

            Categoria cLacteos = crearCategoria(categoriaRepo, "Lácteos");
            Categoria cEmbutidos = crearCategoria(categoriaRepo, "Embutidos");
            Categoria cPanaderia = crearCategoria(categoriaRepo, "Panadería");
            Categoria cBebidas = crearCategoria(categoriaRepo, "Bebidas");
            Categoria cAbarrotes = crearCategoria(categoriaRepo, "Abarrotes");

            Producto p1 = crearProducto(productoRepo, "Yogurt Fresa Gloria 1L", "6.50", 10, 24, cLacteos);
            Producto p2 = crearProducto(productoRepo, "Queso Edam Laive 200g", "9.90", 8, 12, cLacteos);
            Producto p3 = crearProducto(productoRepo, "Leche Evaporada Gloria 400g", "4.20", 20, 48, cLacteos);
            Producto p4 = crearProducto(productoRepo, "Jamonada de Pollo San Fernando 250g", "5.80", 10, 15, cEmbutidos);
            Producto p5 = crearProducto(productoRepo, "Pan de Molde Blanco Bimbo", "7.50", 6, 10, cPanaderia);
            Producto p6 = crearProducto(productoRepo, "Inca Kola 1.5L", "6.00", 12, 36, cBebidas);
            Producto p7 = crearProducto(productoRepo, "Arroz Costeño 1kg", "4.90", 15, 50, cAbarrotes);
            // Producto inicialmente bajo stock minimo para evidenciar alerta CU11 al iniciar
            Producto p8 = crearProducto(productoRepo, "Mantequilla con Sal Gloria 200g", "11.50", 8, 6, cLacteos);

            LocalDate hoy = LocalDate.now();
            LoteVencimiento l1 = crearLote(loteRepo, "LT-1001", p1, 24, hoy.minusDays(10), hoy.plusDays(3), "ROJO");
            LoteVencimiento l2 = crearLote(loteRepo, "LT-1002", p2, 12, hoy.minusDays(8), hoy.plusDays(5), "ROJO");
            LoteVencimiento l3 = crearLote(loteRepo, "LT-1003", p4, 15, hoy.minusDays(5), hoy.plusDays(10), "AMARILLO");
            crearLote(loteRepo, "LT-1004", p5, 10, hoy.minusDays(2), hoy.plusDays(12), "AMARILLO");
            crearLote(loteRepo, "LT-1005", p3, 48, hoy, hoy.plusDays(60), "VERDE");
            crearLote(loteRepo, "LT-1006", p6, 36, hoy, hoy.plusDays(90), "VERDE");
            crearLote(loteRepo, "LT-1007", p7, 50, hoy, hoy.plusDays(120), "VERDE");
            crearLote(loteRepo, "LT-1008", p8, 6, hoy.minusDays(4), hoy.plusDays(14), "AMARILLO");

            LocalDateTime ahora = LocalDateTime.now();
            crearMov(movimientoRepo, l1, p1, repo, "INGRESO", 30, "Recepción proveedor Gloria", ahora.minusDays(10));
            crearMov(movimientoRepo, l1, p1, repo, "VENTA", 6, "Reposición y venta regular", ahora.minusDays(3));
            crearMov(movimientoRepo, l2, p2, repo, "INGRESO", 14, "Recepción proveedor Laive", ahora.minusDays(8));
            crearMov(movimientoRepo, l2, p2, admin, "MERMA", 2, "Empaque dañado en almacén", ahora.minusDays(2));
            crearMov(movimientoRepo, l3, p4, repo, "INGRESO", 15, "Recepción semanal", ahora.minusDays(5));
        };
    }

    private Categoria crearCategoria(CategoriaRepository r, String nombre) {
        Categoria c = new Categoria();
        c.setNombreCategoria(nombre);
        return r.save(c);
    }

    private Producto crearProducto(ProductoRepository r, String nombre, String precio, int min, int total, Categoria c) {
        Producto p = new Producto();
        p.setNombre(nombre);
        p.setPrecioUnitario(new BigDecimal(precio));
        p.setStockMinimo(min);
        p.setStockTotal(total);
        p.setCategoria(c);
        return r.save(p);
    }

    private LoteVencimiento crearLote(LoteVencimientoRepository r, String cod, Producto p, int cant,
                                      LocalDate ing, LocalDate venc, String estado) {
        LoteVencimiento l = new LoteVencimiento();
        l.setCodigoLote(cod);
        l.setProducto(p);
        l.setCantidad(cant);
        l.setFechaIngreso(ing);
        l.setFechaVencimiento(venc);
        l.setEstadoAlerta(estado);
        return r.save(l);
    }

    private void crearMov(MovimientoRepository r, LoteVencimiento l, Producto p, Usuario u,
                          String tipo, int cant, String obs, LocalDateTime fecha) {
        Movimiento m = new Movimiento();
        m.setLote(l);
        m.setProducto(p);
        m.setUsuario(u);
        m.setTipo(tipo);
        m.setCantidad(cant);
        m.setObservacion(obs);
        m.setFechaRegistro(fecha);
        r.save(m);
    }
}
