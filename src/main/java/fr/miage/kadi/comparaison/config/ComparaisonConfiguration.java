package fr.miage.kadi.comparaison.config;

import fr.miage.kadi.comparaison.application.port.out.MagasinsProches;
import fr.miage.kadi.comparaison.application.port.out.PrixDesMagasins;
import fr.miage.kadi.comparaison.application.service.OuAcheterService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Branche le module comparaison : le service, écrit sans Spring, reçoit ici ses ports de sortie. */
@Configuration
class ComparaisonConfiguration {

    @Bean
    OuAcheterService ouAcheterService(MagasinsProches magasins, PrixDesMagasins prix) {
        return new OuAcheterService(magasins, prix);
    }
}
