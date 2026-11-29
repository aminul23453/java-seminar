package hu.seminar.pizza;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import java.nio.file.Path;
import java.util.Map;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

public class ServerWarInitializer extends SpringBootServletInitializer {
    private String configLocation;

    @Override
    public void onStartup(ServletContext context) throws ServletException {
        String code = context.getContextPath().replaceFirst("^/", "");
        if (!code.matches("[a-z0-9]{6}")) {
            throw new ServletException("Use a lowercase six-character Neptun WAR name.");
        }

        String override = System.getProperty("pizza.config." + code);
        Path config = override == null
                ? Path.of("/home", code, ".java-seminar", "application-server.properties")
                : Path.of(override);

        configLocation = config.toAbsolutePath().toUri().toString();
        super.onStartup(context);
    }

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(PizzaApplication.class)
                .profiles("server")
                .properties(Map.of("spring.config.additional-location", configLocation));
    }
}