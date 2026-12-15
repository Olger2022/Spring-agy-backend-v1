package com.andres.course.agy.springboot.springapi.app;

import com.andres.course.agy.springboot.springapi.app.models.Customer;
import com.andres.course.agy.springboot.springapi.app.models.User;
import com.andres.course.agy.springboot.springapi.app.repositories.CustomerRepository;
import com.andres.course.agy.springboot.springapi.app.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Component
@Profile("!test")
public class DataCleaner implements CommandLineRunner {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;

    public DataCleaner(CustomerRepository customerRepository, UserRepository userRepository) {
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        seedInitialUsers();
        seedInitialCustomers();
    }

    private void seedInitialUsers() {
        if (userRepository.count() > 0) {
            return;
        }

        List<User> initialUsers = List.of(
                new User("Admin User", "admin@example.com",
                        "$2a$10$sJyRAQA64B9tvbhW6Zh.iOQL3/ARy.KMw.SkinZRmerVGNJfhVlci",
                        new HashSet<>(Set.of("ROLE_ADMIN", "ROLE_USER"))),
                new User("Standard User", "user@example.com",
                        "$2a$10$9RR4uC76Dy5fkAKAiUcV6OOG7oOgWpa5ir16WUBRouN4VVGERZbsu",
                        new HashSet<>(Set.of("ROLE_USER"))),
                new User("Olger", "olgerec2012@gmail.com",
                        "$2a$10$SLEo8lLtJuj3V1PdTFxTXOYRwXJSSZJrPstdFiaag5Ymu2gombsB6",
                        new HashSet<>(Set.of("ROLE_ADMIN", "ROLE_USER")))
        );

        userRepository.saveAll(initialUsers);
        System.out.println("✅ Se insertaron " + initialUsers.size() + " usuarios iniciales en la base de datos.");
    }

    private void seedInitialCustomers() {
        if (customerRepository.count() > 0) {
            System.out.println("ℹ️ La tabla 'customers' ya contiene registros; se omitió la carga inicial.");
            return;
        }

        // Lista de nombres y apellidos proporcionados
        String[] raw = {
            "BERMEO GUZMAN MARIO ANDRES",
            "BRITO CALLE JUAN DIEGO",
            "CARREÑO RIVERA HENRY PAUL",
            "PAATI ANKUASH RONNAL DAVID",
            "RODONDI BENAVIDES ANGIE ANABEL",
            "SARMIENTO GUTIERREZ ANA LUCIA",
            "UTITIAJ WACHAPA OLMAR DARWIN",
            "ALVARADO COZAR ALEX PAUL",
            "LITUMA TORRES PAOLO FERNANDO",
            "LOPEZ BARRERA JESSICA MARICELA",
            "MERCHAN LUNA FERNANDA VALERIA",
            "CABRERA CABRERA ROSA STEFANIA",
            "RODRIGUEZ LOPEZ CLAUDIO ERMEL",
            "YANKUR JUANK CRISTIAN MAURICIO",
            "ASTUDILLO CEDILLO MARTHA RAQUEL",
            "ANTICH ANTUNISH ELINA ESTHER",
            "TAPIA VALVERDE GINA ELIANA",
            "YAKUM CHUINT KETI DANIELA",
            "AGUILAR MEJIA ANGEL STALIN",
            "SOLDADO CHACHA KATERINE MARILY",
            "VASQUEZ NIVELO NURIA ALEXANDRA",
            "ORTIZ LOZADO FREDY ALEXIS",
            "CARDENAS ORTIZ JONAIKER ISRRAEL",
            "CRESPO ORELLANA FULVIA JANET",
            "ROJAS SUAREZ CHRISTIAN DAMIAN",
            "PEREZ MALLA CARLOS STEEVEN",
            "SACOTO ZUÑIGA FREIMAN MANOLO",
            "SALTOS DIAZ FRANKLIN ROBERTO",
            "WAMPASH KUJA ITATI LIZETH",
            "CAÑAVERAL PAUCAY HENRY ADRIAN",
            "MORA CHILA GUIDO PATRICIO",
            "TORRES DELGADO FRANKLIN RAUL",
            "CORDOVA ZUÑIGA JHINSON JAVIER",
            "TAPIA MOLINA LUIS GABRIEL",
            "ARMIJOS ALVEAR KEVIN JAHNDER",
            "CARRERA GUZMÁN MARÍA JOSÉ",
            "JINTIACH SHARUP RAMIRO ROMULO",
            "MARTINEZ BERMEO JULIO ALEJANDRO",
            "NIVELO CABRERA WILSON IVAN",
            "ROMAN BARZOLA JHON HUMBERTO",
            "RUILOVA MENDEZ JOSE LEONIDAS",
            "VERDUGO GONZALEZ CARLOS JOSÉ",
            "RIVERA SICHA CRISTOFER ANDRES",
            "CARRION ATIAJA KATIA MARGARITA",
            "ENRIQUEZ CALLE JORGE WASHINGTON",
            "ROJAS PERALTA JOSE LUIS",
            "VERDUGO ROJAS DANIEL FERNANDO",
            "LEON MOLINA CRISTIAN PAUL",
            "MALDONADO ORTIZ NESTOR ALFREDO",
            "DIAZ GONZALES JERSON PAUL",
            "JARAMILLO ROJAS MIRIAN JHOIMY",
            "SHICAY LLIVICURA JENNY KARINA",
            "SHARUP ANGEL AMBROSIO",
            "ANDRADE CACERES SINTIA GERMANIA",
            "SANCHEZ PACCHA ESTHELA ANDREINA",
            "CEDEÑO MERA JOSE ANTONIO",
            "FERNANDEZ TENECELA DAMARIS GABRIELA",
            "VEGA KASENT MISHELL PAOLA",
            "JIMBO COYAGO VICTOR MANUEL",
            "VALLEJO CABRERA WIDINSON FABRICIO",
            "PITIUR JIUKAM WILDA JANELA",
            "RIVERA CAJILIMA JULITZA VANESA",
            "ANKUASH ATAMAINT NASHIR OLGUER",
            "PONSHERA ANKUASH NELLY FAVIOLA",
            "SANCHEZ TAPIA NIXON ROBERTO",
            "BARRERA LEON EDEL BEATRIZ",
            "CHAMICO CHUINDIA FELICIANO FREDDY",
            "ORTIZ GARAY MIRTHA MARGOT",
            "ORTIZ PARRA MARLENI ELIZABETH",
            "SARMIENTO GUTIERREZ RITA GRACIELA",
            "CHUINT NURINKIAS MESIAS RAUL",
            "ETSA WAJARAI JAIME PEDRO",
            "MASHINKIASH CHINKIAS MARCELINO LEONARDO",
            "NARANZA NANCHI JAIME TITO",
            "ORELLANA VALLEJO IRENE LEUVINA",
            "SOLDADO CHACHA HENRY PAUL",
            "ROJAS AMON RAUL PATRICIO",
            "NAYAPI CHAMIK DALIA CARMEN",
            "ZAMBRANO VERA ISIDRO LEONARDO",
            "QUIZHPE GUZÑAY MAURO RENE"
        };

        List<Customer> sample = new ArrayList<>();
        int phoneSeq = 1000;
        for (String line : raw) {
            String[] parts = line.trim().split("\\s+");
            if (parts.length < 4) continue; // skip malformed
            String lastname = parts[0] + " " + parts[1];
            // combinar los nombres restantes como nombre completo
            StringBuilder nameBuilder = new StringBuilder();
            for (int i = 2; i < parts.length; i++) {
                if (i > 2) nameBuilder.append(" ");
                nameBuilder.append(parts[i]);
            }
            String name = nameBuilder.toString();
            String emailLocal = sanitizeForEmail(parts[2] + "." + parts[0] + phoneSeq);
            String email = emailLocal + "@logrono.gob.ec";
            String phone = "555-" + phoneSeq;
            sample.add(new Customer(name, lastname, email, phone));
            phoneSeq++;
        }
        customerRepository.saveAll(sample);
        System.out.println("✅ Se insertaron " + sample.size() + " clientes ficticios con datos generados.");
    }

    private String sanitizeForEmail(String input) {
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return normalized.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._-]", "");
    }
}
