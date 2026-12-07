package csd230.lab1.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@Profile("render")
public class RenderSpaConfig implements WebMvcConfigurer {

    private static final String[] DOCUMENT_PATHS = {
            "/",
            "/inventory",
            "/add",
            "/magazines",
            "/add-magazine",
            "/discmags",
            "/add-discmag"
    };

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        for (String path : DOCUMENT_PATHS) {
            registry.addViewController(path)
                    .setViewName("forward:/index.html");
        }
        registry.setOrder(Ordered.HIGHEST_PRECEDENCE);
    }
}