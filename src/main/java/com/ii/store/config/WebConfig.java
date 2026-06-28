package com.ii.store.config;


import com.ii.store.controller.CheckoutController;
import com.ii.store.service.CartService;
import com.ii.store.service.OrderService;
import com.ii.store.service.UserService;
import com.ii.store.util.ConnectionPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;
import org.thymeleaf.spring5.SpringTemplateEngine;
import org.thymeleaf.spring5.templateresolver.SpringResourceTemplateResolver;
import org.thymeleaf.spring5.view.ThymeleafViewResolver;

import javax.servlet.ServletContext;
import java.io.InputStream;
import java.sql.Connection;
import java.util.Locale;
import java.util.Properties;

/**
 * Main configuration class for Spring MVC, Thymeleaf template engine, i18n, and JDBC Data Source.
 */
@Configuration
@EnableWebMvc
@ComponentScan(basePackages = "com.ii.store")
@PropertySource("classpath:application.properties")
public class WebConfig implements WebMvcConfigurer, InitializingBean, DisposableBean {
    private final ServletContext servletContext;
    private static final Logger logger = LoggerFactory.getLogger(WebConfig.class);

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
        resolver.setCacheable(false); //++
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

    @Bean
    public LocaleResolver localeResolver() {
        CookieLocaleResolver resolver = new CookieLocaleResolver();
        resolver.setDefaultLocale(java.util.Locale.ENGLISH); // Язык по умолчанию, если ничего не выбрано
        resolver.setCookieName("client-language");          // Имя куки для хранения языка
        resolver.setCookieMaxAge(3600 * 24 * 30);            // Хранить куку 30 дней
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
    public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
        return new PropertySourcesPlaceholderConfigurer();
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
        Properties props = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (is == null) {
                throw new java.io.FileNotFoundException("Файл application.properties не найден в папке resources!");
            }
            props.load(is);
        }

        String driver = props.getProperty("db.driver");
        String url = props.getProperty("db.url");
        String username = props.getProperty("db.username");
        String password = props.getProperty("db.password");
        int poolSize = Integer.parseInt(props.getProperty("db.pool.size", "10"));

        ConnectionPool.init(driver, url, username, password, poolSize);

        Connection connection = ConnectionPool.getInstance().getConnection();

        try {
            connection.setAutoCommit(true);

            ResourceDatabasePopulator populator = new ResourceDatabasePopulator();

            populator.addScript(new ClassPathResource("schema.sql"));
            populator.addScript(new ClassPathResource("data.sql"));

            populator.populate(connection);

            logger.info("Database 9-table schema and test data successfully initialized automatically.");
        } catch (Exception exc) {
            logger.error("Failed to automatically initialize database tables", exc);
        } finally {
            if (connection != null) {
                ConnectionPool.getInstance().releaseConnection(connection);
            }
        }
    }

    @Override
    public void destroy() throws Exception {
        ConnectionPool.getInstance().destroyPool();
    }

    @Bean
    public CheckoutController checkoutController(CartService cartService, UserService userService, OrderService orderService) {
        return new CheckoutController(cartService, userService, orderService);
    }

}
