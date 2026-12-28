package pl.project;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import pl.project.ui.ClinicFxApplication;

@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        javafx.application.Application.launch(
                ClinicFxApplication.class,
                args
        );
    }
}