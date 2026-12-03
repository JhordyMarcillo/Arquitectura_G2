package com.eurekabank.config;

import com.eurekabank.model.Agencia;
import com.eurekabank.model.Cliente;
import com.eurekabank.model.CodigoQR;
import com.eurekabank.model.Cuenta;
import com.eurekabank.model.Establecimiento;
import com.eurekabank.model.Movimiento;
import com.eurekabank.model.Pago;
import com.eurekabank.model.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceConfiguration;
import jakarta.persistence.PersistenceUnitTransactionType;
import org.hibernate.jpa.HibernatePersistenceProvider;

/**
 * Crea una sola EntityManagerFactory para toda la aplicacion y entrega un
 * EntityManager nuevo por cada unidad de trabajo.
 *
 * La unidad de persistencia "EurekaBankPU" se define con PersistenceConfiguration
 * (Jakarta Persistence 3.2) en lugar de META-INF/persistence.xml: Payara 7 procesa por su
 * cuenta cualquier persistence.xml del WAR y crea una fabrica administrada por el
 * contenedor, que choca con la unidad RESOURCE_LOCAL de Hibernate que usa este proyecto.
 * Las credenciales de MySQL vienen de la configuracion externa (ver Configuracion).
 */
public final class JpaUtil {

    private static volatile EntityManagerFactory fabrica;

    private JpaUtil() {
    }

    public static EntityManager getEntityManager() {
        return obtenerFabrica().createEntityManager();
    }

    /** Equivale al persistence.xml de la guia, escrito en Java. */
    static PersistenceConfiguration unidadDePersistencia() {
        return new PersistenceConfiguration("EurekaBankPU")
                .provider(HibernatePersistenceProvider.class.getName())
                .transactionType(PersistenceUnitTransactionType.RESOURCE_LOCAL)
                .managedClass(Cliente.class)
                .managedClass(Usuario.class)
                .managedClass(Cuenta.class)
                .managedClass(Movimiento.class)
                .managedClass(Establecimiento.class)
                .managedClass(CodigoQR.class)
                .managedClass(Pago.class)
                .managedClass(Agencia.class)
                .property(PersistenceConfiguration.JDBC_DRIVER, "com.mysql.cj.jdbc.Driver")
                .property(PersistenceConfiguration.JDBC_URL, Configuracion.obtenerObligatoria("db.url"))
                .property(PersistenceConfiguration.JDBC_USER, Configuracion.obtenerObligatoria("db.user"))
                .property(PersistenceConfiguration.JDBC_PASSWORD, Configuracion.obtenerObligatoria("db.password"))
                .property("hibernate.dialect", "org.hibernate.dialect.MySQLDialect")
                // Hibernate solo comprueba que las entidades coincidan con las tablas; no las modifica
                .property("hibernate.hbm2ddl.auto", "validate")
                .property("hibernate.show_sql", "false")
                // Pool pequeno: suficiente para el taller y adecuado para una instancia db.t3.micro
                .property("hibernate.connection.pool_size", "5");
    }

    private static EntityManagerFactory obtenerFabrica() {
        if (fabrica == null) {
            synchronized (JpaUtil.class) {
                if (fabrica == null) {
                    fabrica = new HibernatePersistenceProvider().createEntityManagerFactory(unidadDePersistencia());
                }
            }
        }
        return fabrica;
    }

    public static synchronized void close() {
        if (fabrica != null && fabrica.isOpen()) {
            fabrica.close();
        }
        fabrica = null;
    }
}
