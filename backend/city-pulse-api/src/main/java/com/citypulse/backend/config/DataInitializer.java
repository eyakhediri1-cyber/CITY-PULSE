package com.citypulse.backend.config;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.citypulse.backend.entity.Activity;
import com.citypulse.backend.entity.Category;
import com.citypulse.backend.entity.User;
import com.citypulse.backend.repository.ActivityRepository;
import com.citypulse.backend.repository.CategoryRepository;
import com.citypulse.backend.repository.UserRepository;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seed(CategoryRepository categories, ActivityRepository activities, UserRepository users, PasswordEncoder passwordEncoder) {
        return args -> {
            if (categories.count() > 0) return;

            Category culture = new Category("Culture", "Musées, spectacles et visites patrimoniales", "🎭");
            Category sport = new Category("Sport", "Sports, randonnée et aventures", "⚽");
            Category gastronomie = new Category("Gastronomie", "Ateliers culinaires et dégustations", "🍽️");
            Category nature = new Category("Nature", "Sorties nature et activités en plein air", "🌿");
            Category musique = new Category("Musique", "Concerts et scènes locales", "🎵");
            for (Category category : new Category[]{culture, sport, gastronomie, nature, musique}) {
                categories.save(category);
            }

            User demo = new User();
            demo.setFirstName("Inès");
            demo.setLastName("Ben Salem");
            demo.setEmail("demo@citypulse.tn");
            demo.setPassword(passwordEncoder.encode("demo123"));
            users.save(demo);

            add(activities, culture, "Visite guidée Médina de Sousse", "Explorez les ruelles historiques, la ribat et les artisans locaux.", "Sousse", "Medina, Sousse", 35.8256, 10.6366, 12, 32, BigDecimal.valueOf(18));
            add(activities, culture, "Nuit des mosaïques", "Découverte du musée archéologique et atelier mosaïque.", "Sousse", "Musée archéologique", 35.8264, 10.6341, 18, 40, BigDecimal.valueOf(24));
            add(activities, sport, "Kayak au port El Kantaoui", "Session encadrée au départ du port touristique.", "El Kantaoui", "Port El Kantaoui", 35.8957, 10.5945, 8, 24, BigDecimal.valueOf(45));
            add(activities, sport, "Randonnée Bou Kornine", "Randonnée au-dessus de Hammamet avec guide local.", "Hammamet", "Bou Kornine", 36.4051, 10.5955, 20, 28, BigDecimal.valueOf(35));
            add(activities, gastronomie, "Atelier couscous tunisien", "Préparez un couscous traditionnel puis partagez-le.", "Sousse", "Médina Nord", 35.8290, 10.6385, 14, 20, BigDecimal.valueOf(55));
            add(activities, gastronomie, "Dégustation des saveurs de Tunis", "Circuit gourmand dans la médina de Tunis.", "Tunis", "Bab El Bhar", 36.799, 10.174, 16, 22, BigDecimal.valueOf(38));
            add(activities, nature, "Balade en forêt de Bouhedma", "Observation de la faune et découverte de l'écosystème.", "Sidi Bouzid", "Parc national Bouhedma", 34.646, 9.483, 22, 18, BigDecimal.valueOf(30));
            add(activities, nature, "Lever de soleil à Kuriat", "Sortie bateau écologique autour des îles Kuriat.", "Monastir", "Marina Monastir", 35.757, 10.820, 10, 16, BigDecimal.valueOf(65));
            add(activities, musique, "Concert Sunset à la Ribat", "Concert acoustique face aux remparts de Sousse.", "Sousse", "Ribat de Sousse", 35.8277, 10.6378, 25, 150, BigDecimal.valueOf(28));
            add(activities, musique, "Jazz au cœur de Tunis", "Soirée jazz dans une salle intimiste du centre-ville.", "Tunis", "Ville de Tunis", 36.8065, 10.1815, 18, 80, BigDecimal.valueOf(32));
            add(activities, culture, "Atelier poterie de Nabeul", "Façonnage et décoration d'une pièce artisanale.", "Nabeul", "Centre-ville", 36.452, 10.735, 12, 16, BigDecimal.valueOf(42));
            add(activities, sport, "Vélo urbain de La Marsa", "Circuit côtier encadré jusqu'à Gammarth.", "La Marsa", "Corniche", 36.878, 10.325, 20, 25, BigDecimal.valueOf(27));
            add(activities, gastronomie, "Marché et saveurs de Kairouan", "Visite culinaire autour des spécialités locales.", "Kairouan", "Place centrale", 35.678, 10.096, 15, 20, BigDecimal.valueOf(36));
            add(activities, nature, "Étoiles du désert", "Soirée astronomique au pied de Ksar Ghilane.", "Kebili", "Ksar Ghilane", 32.989, 9.633, 30, 35, BigDecimal.valueOf(70));
            add(activities, musique, "Malouf à Monastir", "Concert traditionnel tunisien dans un lieu patrimonial.", "Monastir", "Ribat", 35.776, 10.833, 20, 100, BigDecimal.valueOf(22));
        };
    }

    private void add(ActivityRepository repository, Category category, String title, String description,
                     String location, String address, double latitude, double longitude,
                     int days, int capacity, BigDecimal price) {
        Activity activity = new Activity();
        activity.setTitle(title);
        activity.setDescription(description);
        activity.setLocation(location);
        activity.setAddress(address);
        activity.setLatitude(latitude);
        activity.setLongitude(longitude);
        activity.setStartDate(LocalDateTime.now().plusDays(days).withHour(10).withMinute(0).withSecond(0).withNano(0));
        activity.setEndDate(activity.getStartDate().plusHours(3));
        activity.setPrice(price);
        activity.setCapacity(capacity);
        activity.setAvailablePlaces(capacity);
        activity.setCategory(category);
        activity.setImageUrl("https://images.unsplash.com/photo-1539650116574-75c0c6d73f6e?auto=format&fit=crop&w=900&q=80");
        repository.save(activity);
    }
}
