package com.example.kanban_backend.config;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.annotation.Configuration;

/**
 * Bảo đảm bean {@code entityManagerFactory} chờ Flyway migrate xong (bean {@code flywayInitializer})
 * trước khi Hibernate khởi tạo — cần khi dùng {@code ddl-auto: validate}.
 */
@Configuration(proxyBeanMethods = false)
public class FlywayEntityManagerFactoryOrderingConfiguration implements BeanFactoryPostProcessor {

    private static final String[] FLYWAY_INIT_BEAN_NAMES = { "flywayInitializer", "flywayMigrationInitializer" };

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        if (!beanFactory.containsBeanDefinition("entityManagerFactory")) {
            return;
        }
        String flywayInit = null;
        for (String name : FLYWAY_INIT_BEAN_NAMES) {
            if (beanFactory.containsBeanDefinition(name)) {
                flywayInit = name;
                break;
            }
        }
        if (flywayInit == null) {
            return;
        }
        BeanDefinition em = beanFactory.getBeanDefinition("entityManagerFactory");
        Set<String> dependsOn = new LinkedHashSet<>();
        String[] existing = em.getDependsOn();
        if (existing != null) {
            dependsOn.addAll(Arrays.asList(existing));
        }
        dependsOn.add(flywayInit);
        em.setDependsOn(dependsOn.toArray(String[]::new));
    }
}
