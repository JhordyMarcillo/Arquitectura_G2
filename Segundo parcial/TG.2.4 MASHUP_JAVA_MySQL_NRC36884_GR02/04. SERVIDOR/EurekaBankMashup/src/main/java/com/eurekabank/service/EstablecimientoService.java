package com.eurekabank.service;

import com.eurekabank.config.JpaUtil;
import com.eurekabank.model.Cuenta;
import com.eurekabank.model.Establecimiento;
import com.eurekabank.repository.CuentaRepository;
import com.eurekabank.repository.EstablecimientoRepository;
import jakarta.persistence.EntityManager;
import java.util.List;

/** Registro y consulta de comercios (RF11). Lo usa el administrador. */
public class EstablecimientoService {

    public List<Establecimiento> listar() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return new EstablecimientoRepository(em).listarTodos();
        } finally {
            em.close();
        }
    }

    public Establecimiento registrar(String nombre, String ruc, String direccion, String telefono,
                                     String correo, String numeroCuentaReceptora) {
        if (vacio(nombre) || vacio(ruc) || vacio(numeroCuentaReceptora)) {
            throw new NegocioException("Nombre, RUC y cuenta receptora son obligatorios");
        }
        if (!ruc.trim().matches("\\d{13}")) {
            throw new NegocioException("El RUC debe tener 13 dígitos");
        }
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            EstablecimientoRepository establecimientos = new EstablecimientoRepository(em);
            Cuenta cuenta = new CuentaRepository(em).buscarPorNumero(numeroCuentaReceptora.trim());
            if (cuenta == null || !cuenta.estaActiva()) {
                throw new NegocioException("La cuenta receptora no existe o no está activa");
            }
            if (establecimientos.existeRuc(ruc.trim())) {
                throw new NegocioException("Ya existe un establecimiento con ese RUC");
            }
            if (establecimientos.cuentaYaRecibePagos(cuenta.getIdCuenta())) {
                throw new NegocioException("Esa cuenta ya es la cuenta receptora de otro comercio");
            }
            Establecimiento nuevo = new Establecimiento();
            nuevo.setNombre(nombre.trim());
            nuevo.setRuc(ruc.trim());
            nuevo.setDireccion(texto(direccion));
            nuevo.setTelefono(texto(telefono));
            nuevo.setCorreo(texto(correo));
            nuevo.setCuentaReceptora(cuenta);
            nuevo.setEstado(Establecimiento.ACTIVO);
            establecimientos.guardar(nuevo);
            em.getTransaction().commit();
            return nuevo;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    private static boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }

    private static String texto(String valor) {
        return vacio(valor) ? null : valor.trim();
    }
}
