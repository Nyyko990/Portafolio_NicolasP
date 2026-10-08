package Portafolio_NicolasP;

import java.nio.file.Paths;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // Carpeta base de las imágenes subidas
    @Value("${app.uploads.dir:uploads}")
    private String uploadsDir;

    // Publica las imágenes guardadas en disco bajo la ruta /uploads/**
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String ruta = Paths.get(uploadsDir).toAbsolutePath().normalize().toUri().toString();
        if (!ruta.endsWith("/")) {
            ruta += "/";
        }
        registry.addResourceHandler("/uploads/**").addResourceLocations(ruta);
    }
}
