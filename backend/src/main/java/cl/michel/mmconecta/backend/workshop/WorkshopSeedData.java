package cl.michel.mmconecta.backend.workshop;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class WorkshopSeedData {
    @Bean
    CommandLineRunner seedWorkshops(WorkshopRepository repository) {
        return arguments -> {
            if (repository.count() == 0) {
                repository.save(new Workshop(
                        "Técnicas de chocolate",
                        "Chocolatería",
                        "Taller introductorio para trabajar cobertura y rellenos."
                ));
                repository.save(new Workshop(
                        "Vitrina de temporada",
                        "Pastelería",
                        "Ideas de presentación para productos de temporada."
                ));
            }
        };
    }
}
