package com.ii.store.config;


import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;
import org.thymeleaf.spring5.SpringTemplateEngine;
import org.thymeleaf.spring5.templateresolver.SpringResourceTemplateResolver;
import org.thymeleaf.spring5.view.ThymeleafViewResolver;

import javax.servlet.ServletContext;
import java.util.Locale;

/**
 * Main configuration class for Spring MVC, Thymeleaf template engine, i18n, and JDBC Data Source.
 */
@Configuration
@EnableWebMvc
@ComponentScan(basePackages = "com.ii.store")
@PropertySource("classpath:application.properties")
public class WebConfig implements WebMvcConfigurer, InitializingBean, DisposableBean {
    private final ServletContext servletContext;

    @Value("${db.driver}")
    private String dbDriver;

    @Value("${db.url}")
    private String dbUrl;

    @Value("${db.username}")
    private String dbUserName;

    @Value("${db.password}")
    private String dbPassword;

    @Value("${db.pool.size}")
    private int dbPoolSize;

    /**
     * Constructs WebConfig with the application servlet context.
     *
     * @param servletContext the servlet context of the web application
     */
    public WebConfig(final ServletContext servletContext) {
        this.servletContext = servletContext;
    }

    /**
     * Configures the Thymeleaf template resolver to locate HTML files inside /WEB-INF/templates/.
     *
     * @return the configured SpringResourceTemplateResolver instance
     */
    @Bean
    public SpringResourceTemplateResolver templateResolver() {
        SpringResourceTemplateResolver resolver = new SpringResourceTemplateResolver();
        resolver.setPrefix("/WEB-INF/templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML");
        resolver.setCharacterEncoding("UTF-8");
        return resolver;
    }

    /**
     * Integrates the Thymeleaf template resolver with the Spring application context.
     *
     * @return the configured SpringTemplateEngine instance
     */
    @Bean
    public SpringTemplateEngine templateEngine() {
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(templateResolver());
        engine.setMessageSource(messageSource());
        return engine;
    }

    /**
     * Configures the view resolver to render Thymeleaf HTML templates based on controller names.
     *
     * @return the ThymeleafViewResolver instance
     */
    @Bean
    public ThymeleafViewResolver viewResolver() {
        ThymeleafViewResolver resolver = new ThymeleafViewResolver();
        resolver.setTemplateEngine(templateEngine());
        resolver.setCharacterEncoding("UTF-8");
        return resolver;
    }

    /**
     * Configures the message source bundle location for internationalization (i18n).
     *
     * @return the MessageSource instance loading properties files from resources/i18n/
     */
    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource source = new ReloadableResourceBundleMessageSource();
        source.setBasename("classpath:i18n/messages");
        source.setDefaultEncoding("UTF-8");
        source.setCacheSeconds(0); // Отключаем кэш для моментального обновления
        return source;
    }

    /**
     * Configures the locale resolver strategy to store the user's selected language in the session.
     *
     * @return the LocaleResolver instance initialized with English as the default locale
     */
    @Bean
    public LocaleResolver localeResolver() {
        SessionLocaleResolver resolver = new SessionLocaleResolver();
        resolver.setDefaultLocale(Locale.ENGLISH);
        return resolver;
    }

    /**
     * Intercepts web requests to detect and process manual locale changes via url parameter (?lang=).
     *
     * @return the LocaleChangeInterceptor instance configured with parameter name 'lang'
     */
    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");
        return interceptor;
    }

    @Bean
    public static org.springframework.context.support.PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
        return new org.springframework.context.support.PropertySourcesPlaceholderConfigurer();
    }

    /**
     * Registers the web interceptors into the application execution pipeline.
     *
     * @param registry the interceptor registry container
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor());
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        // Читаем файл свойств напрямую через загрузчик классов Java
        java.util.Properties props = new java.util.Properties();
        try (java.io.InputStream is = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (is == null) {
                throw new java.io.FileNotFoundException("Файл application.properties не найден в папке resources!");
            }
            props.load(is);
        }

        // Извлекаем параметры напрямую из прочитанного файла
        String driver = props.getProperty("db.driver");
        String url = props.getProperty("db.url");
        String username = props.getProperty("db.username");
        String password = props.getProperty("db.password");
        int poolSize = Integer.parseInt(props.getProperty("db.pool.size", "10"));

        // Инициализируем наш кастомный пул соединений гарантированно заполненными данными
        com.ii.store.util.ConnectionPool.init(driver, url, username, password, poolSize);
    }

    @Override
    public void destroy() throws Exception {
        com.ii.store.util.ConnectionPool.getInstance().destroyPool();
    }
}
