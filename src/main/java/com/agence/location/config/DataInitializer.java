package com.agence.location.config;

import com.agence.location.dao.AgenceRepository;
import com.agence.location.dao.CategorieRepository;
import com.agence.location.dao.OptionRepository;
import com.agence.location.dao.RoleRepository;
import com.agence.location.dao.TarifSaisonnierRepository;
import com.agence.location.dao.UtilisateurRepository;
import com.agence.location.dao.VehiculeRepository;
import com.agence.location.entities.Agence;
import com.agence.location.entities.Categorie;
import com.agence.location.entities.Option;
import com.agence.location.entities.Role;
import com.agence.location.entities.TarifSaisonnier;
import com.agence.location.entities.Utilisateur;
import com.agence.location.entities.Vehicule;
import com.agence.location.entities.enums.BoiteVitesse;
import com.agence.location.entities.enums.Carburant;
import com.agence.location.entities.enums.CategorieType;
import com.agence.location.entities.enums.RoleNom;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

/** Initialise les rôles, un compte administrateur et (optionnellement) des données de démonstration. */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final AgenceRepository agenceRepository;
    private final CategorieRepository categorieRepository;
    private final OptionRepository optionRepository;
    private final TarifSaisonnierRepository tarifRepository;
    private final VehiculeRepository vehiculeRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username:admin}")
    private String adminUsername;

    @Value("${app.admin.password:Admin@12345}")
    private String adminPassword;

    @Value("${app.admin.email:admin@location-voitures.local}")
    private String adminEmail;

    @Value("${app.seed-demo:true}")
    private boolean seedDemo;

    @Override
    @Transactional
    public void run(String... args) {
        for (RoleNom nom : RoleNom.values()) {
            if (roleRepository.findByNom(nom).isEmpty()) {
                roleRepository.save(Role.builder().nom(nom).build());
            }
        }
        if (!utilisateurRepository.existsByUsername(adminUsername)) {
            Role admin = roleRepository.findByNom(RoleNom.ADMIN).orElseThrow();
            utilisateurRepository.save(Utilisateur.builder()
                    .username(adminUsername)
                    .password(passwordEncoder.encode(adminPassword))
                    .email(adminEmail)
                    .roles(Set.of(admin))
                    .build());
            log.warn("Compte administrateur créé : « {} » (changez son mot de passe !)", adminUsername);
        }
        if (seedDemo && agenceRepository.count() == 0) {
            donneesDemo();
        }
    }

    private void donneesDemo() {
        Agence tunis = agenceRepository.save(Agence.builder()
                .nom("Agence Tunis Centre").ville("Tunis").adresse("Avenue Habib Bourguiba").telephone("71000000").build());
        Agence sfax = agenceRepository.save(Agence.builder()
                .nom("Agence Sfax").ville("Sfax").adresse("Route de Tunis").telephone("74000000").build());

        Categorie citadine = categorie(CategorieType.CITADINE, "35.00", "300.00");
        Categorie berline = categorie(CategorieType.BERLINE, "55.00", "500.00");
        Categorie suv = categorie(CategorieType.SUV, "80.00", "800.00");
        categorie(CategorieType.UTILITAIRE, "65.00", "600.00");

        optionRepository.save(Option.builder().libelle("GPS").prixParJour(new BigDecimal("5.00")).build());
        optionRepository.save(Option.builder().libelle("Siège bébé").prixParJour(new BigDecimal("4.00")).build());
        optionRepository.save(Option.builder().libelle("Conducteur additionnel").prixParJour(new BigDecimal("8.00")).build());

        int annee = LocalDate.now().getYear();
        tarifRepository.save(TarifSaisonnier.builder().nom("Haute saison estivale")
                .dateDebut(LocalDate.of(annee, 7, 1)).dateFin(LocalDate.of(annee, 8, 31))
                .coefficient(new BigDecimal("1.30")).build());
        tarifRepository.save(TarifSaisonnier.builder().nom("Basse saison")
                .dateDebut(LocalDate.of(annee, 11, 1)).dateFin(LocalDate.of(annee, 12, 15))
                .coefficient(new BigDecimal("0.90")).build());

        vehicule("123 TUN 4567", "Renault", "Clio", 2023, 12000, Carburant.ESSENCE, 5, tunis, citadine);
        vehicule("234 TUN 5678", "Peugeot", "508", 2022, 30500, Carburant.DIESEL, 5, tunis, berline);
        vehicule("345 TUN 6789", "Hyundai", "Tucson", 2024, 8000, Carburant.HYBRIDE, 5, tunis, suv);
        vehicule("456 TUN 7890", "Kia", "Picanto", 2023, 20000, Carburant.ESSENCE, 4, sfax, citadine);
        vehicule("567 TUN 8901", "Dacia", "Duster", 2023, 15000, Carburant.DIESEL, 5, sfax, suv);
        log.info("Données de démonstration créées (2 agences, 4 catégories, 5 véhicules).");
    }

    private Categorie categorie(CategorieType type, String prix, String caution) {
        return categorieRepository.save(Categorie.builder().libelle(type)
                .prixJournalier(new BigDecimal(prix)).caution(new BigDecimal(caution)).build());
    }

    private void vehicule(String immat, String marque, String modele, int annee, int km,
                          Carburant carburant, int places, Agence agence, Categorie categorie) {
        vehiculeRepository.save(Vehicule.builder()
                .immatriculation(immat).marque(marque).modele(modele).annee(annee)
                .kilometrage(km).kmDerniereRevision(km)
                .carburant(carburant).boiteVitesse(BoiteVitesse.MANUELLE).nbPlaces(places)
                .agence(agence).categorie(categorie).build());
    }
}
