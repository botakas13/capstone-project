package com.ii.store.config;

import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

/**
 * Web application initializer replacing the traditional web.xml file to bootstrap Spring MVC.
 */
public class AppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    /**
     * Specifies configuration classes for the root application context.
     *
     * @return null as all configurations are managed locally in the servlet context class
     */
    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class<?>[] { WebConfig.class, SecurityConfig.class };   //всё  в WebConfig
    }

    /**
     * Specifies the configuration classes to be loaded into the web servlet context.
     *
     * @return an array containing the WebConfig configuration class reference
     */
    @Override
    protected Class<?>[] getServletConfigClasses() {
        return null;
    }

    /**
     * Defines the URL mapping paths that will be routed to the Spring DispatcherServlet.
     *
     * @return a string array that maps the root path pattern to capture all incoming requests
     */
    @Override
    protected String[] getServletMappings() {
        return new String[]{"/"}; // Перехватывать абсолютно все URL-запросы к сайту
    }
}
