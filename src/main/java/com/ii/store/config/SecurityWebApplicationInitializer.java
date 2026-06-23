package com.ii.store.config;

import org.springframework.security.web.context.AbstractSecurityWebApplicationInitializer;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;

/**
 * Web application initializer that automatically registers the Spring Security filter chain
 * (springSecurityFilterChain) within the Servlet context.
 * Essential for enabling Spring Security processing in a non-Spring Boot environment.
 */
public class SecurityWebApplicationInitializer extends AbstractSecurityWebApplicationInitializer {

}
