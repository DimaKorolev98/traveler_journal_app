package com.example.traveler.journal.config;

import com.example.traveler.journal.model.Travel;
import com.example.traveler.journal.model.User;
import com.example.traveler.journal.repository.TravelRepository;
import com.example.traveler.journal.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;

@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository,
                                   TravelRepository travelRepository,
                                   PasswordEncoder passwordEncoder) {
        return args -> {
            log.info("=== Начинаем инициализацию базы данных ===");

            // Create demo users
            User user1 = new User();
            user1.setUsername("traveler1");
            user1.setPassword(passwordEncoder.encode("password123"));
            user1.setEmail("traveler1@example.com");
            user1.setFullName("Иван Путешественников");
            user1 = userRepository.save(user1);
            log.info("Создан пользователь: {} с паролем: password123", user1.getUsername());
            log.info("Хэш пароля: {}", user1.getPassword());

            User user2 = new User();
            user2.setUsername("traveler2");
            user2.setPassword(passwordEncoder.encode("password123"));
            user2.setEmail("traveler2@example.com");
            user2.setFullName("Мария Открывателева");
            user2 = userRepository.save(user2);
            log.info("Создан пользователь: {} с паролем: password123", user2.getUsername());

            // Test password verification
            boolean passwordMatches = passwordEncoder.matches("password123", user1.getPassword());
            log.info("Проверка пароля для traveler1: {}", passwordMatches);

            // Create demo travels
            Travel travel1 = new Travel();
            travel1.setTitle("Путешествие по Золотому кольцу");
            travel1.setDescription("Удивительное путешествие по древним городам России");
            travel1.setLocation("Россия, Золотое кольцо");
            travel1.setLatitude(56.326887);
            travel1.setLongitude(38.155551);
            travel1.setStartDate(LocalDate.of(2025, 6, 1));
            travel1.setEndDate(LocalDate.of(2025, 6, 15));
            travel1.setCost(new BigDecimal("75000.00"));
            travel1.setCulturalHeritageSites(Arrays.asList(
                    "Троице-Сергиева Лавра",
                    "Суздальский Кремль",
                    "Церковь Покрова на Нерли"
            ));
            travel1.setPlacesToVisit(Arrays.asList(
                    "Сергиев Посад",
                    "Переславль-Залесский",
                    "Ростов Великий",
                    "Ярославль"
            ));
            travel1.setRating(4.5);
            travel1.setImageUrl("https://images.unsplash.com/photo-1569336415962-a4bd9f69c07c?w=800");
            travel1.setUser(user1);
            travelRepository.save(travel1);
            log.info("Создано путешествие: {}", travel1.getTitle());

            Travel travel2 = new Travel();
            travel2.setTitle("Камчатка - край вулканов");
            travel2.setDescription("Незабываемое приключение на Камчатке");
            travel2.setLocation("Россия, Камчатский край");
            travel2.setLatitude(53.016674);
            travel2.setLongitude(158.649963);
            travel2.setStartDate(LocalDate.of(2025, 8, 10));
            travel2.setEndDate(LocalDate.of(2025, 8, 25));
            travel2.setCost(new BigDecimal("150000.00"));
            travel2.setCulturalHeritageSites(Arrays.asList(
                    "Стоянка древних коряков",
                    "Музей вулканологии"
            ));
            travel2.setPlacesToVisit(Arrays.asList(
                    "Вулкан Ключевская Сопка",
                    "Долина Гейзеров",
                    "Авачинская бухта"
            ));
            travel2.setRating(4.8);
            travel2.setImageUrl("https://images.unsplash.com/photo-1580651315530-69c8e0026377?w=800");
            travel2.setUser(user2);
            travelRepository.save(travel2);
            log.info("Создано путешествие: {}", travel2.getTitle());

            Travel travel3 = new Travel();
            travel3.setTitle("Алтай - сила природы");
            travel3.setDescription("Пеший поход по Алтайским горам");
            travel3.setLocation("Россия, Республика Алтай");
            travel3.setLatitude(51.957779);
            travel3.setLongitude(85.964783);
            travel3.setStartDate(LocalDate.of(2025, 7, 20));
            travel3.setEndDate(LocalDate.of(2025, 8, 5));
            travel3.setCost(new BigDecimal("95000.00"));
            travel3.setCulturalHeritageSites(Arrays.asList(
                    "Петроглифы Калбак-Таш",
                    "Курганы пазырыкской культуры"
            ));
            travel3.setPlacesToVisit(Arrays.asList(
                    "Гора Белуха",
                    "Телецкое озеро",
                    "Чуйский тракт"
            ));
            travel3.setRating(4.7);
            travel3.setImageUrl("https://images.unsplash.com/photo-1590073242678-70ee3fc28e8e?w=800");
            travel3.setUser(user1);
            travelRepository.save(travel3);
            log.info("Создано путешествие: {}", travel3.getTitle());

            // Проверка созданных пользователей
            log.info("=== Проверка пользователей в базе ===");
            userRepository.findAll().forEach(user -> {
                log.info("Пользователь: {}, Email: {}", user.getUsername(), user.getEmail());
            });

            log.info("=== Инициализация базы данных завершена ===");
        };
    }
}