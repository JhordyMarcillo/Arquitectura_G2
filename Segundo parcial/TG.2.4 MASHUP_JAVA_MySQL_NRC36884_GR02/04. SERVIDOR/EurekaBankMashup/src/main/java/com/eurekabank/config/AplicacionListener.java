package com.eurekabank.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/** Libera la EntityManagerFactory (y sus conexiones a RDS) al detener o redesplegar la aplicacion. */
@WebListener
public class AplicacionListener implements ServletContextListener {

    @Override
    public void contextDestroyed(ServletContextEvent evento) {
        JpaUtil.close();
    }
}
