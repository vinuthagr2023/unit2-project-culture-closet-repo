
package com.example.unit2_project_culture_closet;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // Configure Spring Boot to serve uploaded images from the uploads folder
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        // Get the absolute path to the uploads folder and convert it to a URI string
        String uploadPath = Path.of("uploads")
                .toAbsolutePath()
                .toUri()
                .toString();

        // Map browser requests starting with /uploads/ to the uploads folder.
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadPath);

    }
}
