package com.framework.backend.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Properties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.PropertiesPropertySource;
import org.springframework.core.io.ClassPathResource;

/**
 * 以最低优先级加载各模块默认配置，业务项目 application.properties 中的同名配置可直接覆盖。
 *
 * @author fucong
 */
public class DefaultPropertiesEnvironmentPostProcessor
    implements EnvironmentPostProcessor, Ordered {

  private static final String PROPERTY_SOURCE_NAME = "frameworkModuleDefaults";

  private static final List<String> DEFAULT_PROPERTY_FILES =
      List.of(
          "framework-default.properties",
          "security-default.properties",
          "utility-default.properties");

  @Override
  public void postProcessEnvironment(
      ConfigurableEnvironment environment, SpringApplication application) {
    if (environment.getPropertySources().contains(PROPERTY_SOURCE_NAME)) {
      return;
    }
    Properties properties = new Properties();
    ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
    for (String fileName : DEFAULT_PROPERTY_FILES) {
      loadIfPresent(properties, fileName, classLoader);
    }
    if (properties.isEmpty()) {
      return;
    }
    // addLast：优先级最低，业务侧 application.properties / 环境变量等均可覆盖
    environment
        .getPropertySources()
        .addLast(new PropertiesPropertySource(PROPERTY_SOURCE_NAME, properties));
  }

  private void loadIfPresent(Properties target, String fileName, ClassLoader classLoader) {
    ClassPathResource resource = new ClassPathResource(fileName, classLoader);
    if (!resource.exists()) {
      return;
    }
    try (InputStream inputStream = resource.getInputStream()) {
      Properties fileProperties = new Properties();
      fileProperties.load(inputStream);
      target.putAll(fileProperties);
    } catch (IOException ex) {
      throw new IllegalStateException("Failed to load default properties: " + fileName, ex);
    }
  }

  @Override
  public int getOrder() {
    return Ordered.LOWEST_PRECEDENCE;
  }
}
