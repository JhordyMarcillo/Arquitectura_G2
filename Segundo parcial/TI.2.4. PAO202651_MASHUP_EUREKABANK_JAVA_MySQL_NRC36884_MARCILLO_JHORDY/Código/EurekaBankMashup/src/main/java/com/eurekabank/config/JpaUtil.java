package com.eurekabank.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.SharedCacheMode;
import jakarta.persistence.ValidationMode;
import jakarta.persistence.spi.ClassTransformer;
import jakarta.persistence.spi.PersistenceUnitInfo;
import jakarta.persistence.spi.PersistenceUnitTransactionType;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import javax.sql.DataSource;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.hibernate.jpa.HibernatePersistenceProvider;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * Crea una sola EntityManagerFactory (Hibernate, RESOURCE_LOCAL) para toda la aplicación.
 *
 * La unidad de persistencia está en META-INF/eurekabank-persistence.xml (mismo formato que
 * persistence.xml). Se usa otro nombre porque Payara intenta administrar por su cuenta cualquier
 * META-INF/persistence.xml que encuentre y eso choca con Hibernate dentro del WAR.
 *
 * Las credenciales NO van en el código: se leen de las variables de entorno DB_URL, DB_USER y
 * DB_PASSWORD (o de propiedades del sistema con el mismo nombre).
 */
public final class JpaUtil {

    private static final String ARCHIVO = "META-INF/eurekabank-persistence.xml";
    private static volatile EntityManagerFactory factory;

    private JpaUtil() {
    }

    private static String leer(String nombre) {
        String valor = System.getenv(nombre);
        if (valor == null || valor.isBlank()) {
            valor = System.getProperty(nombre);
        }
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }

    private static EntityManagerFactory fabrica() {
        if (factory == null) {
            synchronized (JpaUtil.class) {
                if (factory == null) {
                    Unidad unidad = Unidad.cargar(ARCHIVO);
                    Map<String, Object> props = new HashMap<>();
                    String url = leer("DB_URL");
                    String user = leer("DB_USER");
                    String pass = leer("DB_PASSWORD");
                    if (url != null) props.put("jakarta.persistence.jdbc.url", url);
                    if (user != null) props.put("jakarta.persistence.jdbc.user", user);
                    if (pass != null) props.put("jakarta.persistence.jdbc.password", pass);
                    factory = new HibernatePersistenceProvider().createContainerEntityManagerFactory(unidad, props);
                }
            }
        }
        return factory;
    }

    public static EntityManager getEntityManager() {
        return fabrica().createEntityManager();
    }

    public static void close() {
        if (factory != null && factory.isOpen()) {
            factory.close();
        }
    }

    /** Unidad de persistencia leída del XML: nombre, clases de entidad y propiedades. */
    private static final class Unidad implements PersistenceUnitInfo {
        private final String nombre;
        private final List<String> clases;
        private final Properties propiedades;

        private Unidad(String nombre, List<String> clases, Properties propiedades) {
            this.nombre = nombre;
            this.clases = clases;
            this.propiedades = propiedades;
        }

        static Unidad cargar(String recurso) {
            ClassLoader cl = JpaUtil.class.getClassLoader();
            try (InputStream in = cl.getResourceAsStream(recurso)) {
                if (in == null) {
                    throw new IllegalStateException("No se encontró " + recurso);
                }
                DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
                dbf.setNamespaceAware(true);
                dbf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
                dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
                Document doc = dbf.newDocumentBuilder().parse(in);
                Element pu = (Element) doc.getElementsByTagNameNS("*", "persistence-unit").item(0);
                List<String> clases = new ArrayList<>();
                NodeList nodos = pu.getElementsByTagNameNS("*", "class");
                for (int i = 0; i < nodos.getLength(); i++) {
                    clases.add(nodos.item(i).getTextContent().trim());
                }
                Properties props = new Properties();
                NodeList ps = pu.getElementsByTagNameNS("*", "property");
                for (int i = 0; i < ps.getLength(); i++) {
                    Element p = (Element) ps.item(i);
                    props.setProperty(p.getAttribute("name"), p.getAttribute("value"));
                }
                return new Unidad(pu.getAttribute("name"), clases, props);
            } catch (IllegalStateException e) {
                throw e;
            } catch (Exception e) {
                throw new IllegalStateException("No se pudo leer " + recurso, e);
            }
        }

        @Override public String getPersistenceUnitName() { return nombre; }
        @Override public String getPersistenceProviderClassName() { return HibernatePersistenceProvider.class.getName(); }
        @Override public PersistenceUnitTransactionType getTransactionType() { return PersistenceUnitTransactionType.RESOURCE_LOCAL; }
        @Override public DataSource getJtaDataSource() { return null; }
        @Override public DataSource getNonJtaDataSource() { return null; }
        @Override public List<String> getMappingFileNames() { return Collections.emptyList(); }
        @Override public List<URL> getJarFileUrls() { return Collections.emptyList(); }
        @Override public URL getPersistenceUnitRootUrl() { return null; }
        @Override public List<String> getManagedClassNames() { return clases; }
        @Override public boolean excludeUnlistedClasses() { return true; }
        @Override public SharedCacheMode getSharedCacheMode() { return SharedCacheMode.UNSPECIFIED; }
        @Override public ValidationMode getValidationMode() { return ValidationMode.NONE; }
        @Override public Properties getProperties() { return propiedades; }
        @Override public String getPersistenceXMLSchemaVersion() { return "3.1"; }
        @Override public ClassLoader getClassLoader() { return JpaUtil.class.getClassLoader(); }
        @Override public void addTransformer(ClassTransformer transformer) { /* sin mejora de bytecode */ }
        @Override public ClassLoader getNewTempClassLoader() { return null; }
    }
}
