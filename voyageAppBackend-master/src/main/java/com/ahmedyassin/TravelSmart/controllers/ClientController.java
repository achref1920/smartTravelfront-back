package com.ahmedyassin.TravelSmart.controllers;

import com.ahmedyassin.TravelSmart.dto.RegisterClientRequest;
import com.ahmedyassin.TravelSmart.dto.UpdateProfileRequest;
import com.ahmedyassin.TravelSmart.entities.Client;
import com.ahmedyassin.TravelSmart.services.ClientService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/client")
public class ClientController {

    private final ClientService clientService;


    public ClientController(ClientService clientService) {
        this.clientService = clientService;

    }

    // ----- Inscription -----
    @PostMapping("/register")
    public ResponseEntity<Client> registerClient(@RequestBody RegisterClientRequest request) {
        Client client = new Client();
        client.setEmail(request.getEmail());
        client.setPassword(request.getPassword());
        client.setFirstName(request.getFirstName());
        client.setTelephone(request.getTelephone());
        client.setLastName(request.getLastName());
        client.setEnabled(false); // ou true selon ton flux

        Client saved = clientService.register(client);
        return ResponseEntity.ok(saved);
    }

    // ----- Confirmation du compte via token -----
    @GetMapping("/confirm")
    public ResponseEntity<String> confirm(@RequestParam String token) {
        try {
            clientService.confirmAccount(token);
            return ResponseEntity.ok("Compte confirmé avec succès !");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ----- Login -----
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        try {
            Client client = clientService.login(body.get("email"), body.get("password"));
            return ResponseEntity.ok(client);

        } catch (RuntimeException e) {

            switch (e.getMessage()) {
                case "NO_ACCOUNT":
                    return ResponseEntity.status(404).body("Aucun compte associé à cet email.");
                case "ACCOUNT_DISABLED":
                    return ResponseEntity.status(403).body("Compte non activé. Vérifiez votre email.");
                case "INVALID_CREDENTIALS":
                    return ResponseEntity.status(400).body("Email ou mot de passe incorrect.");
                default:
                    return ResponseEntity.badRequest().body("Erreur inconnue.");
            }
        }
    }


    // ----- Mot de passe oublié -----
    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(@RequestBody Map<String, String> body) {
        try {
            clientService.forgotPassword(body.get("email"));
            Map<String, String> response = new HashMap<>();
            response.put("message", "Email envoyé pour réinitialiser le mot de passe");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> response = new HashMap<>();
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    // ----- Réinitialisation du mot de passe côté Android -----
    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(@RequestBody Map<String, String> body) {
        try {
            String token = body.get("token");
            String newPassword = body.get("newPassword");

            clientService.resetPassword(token, newPassword);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Mot de passe réinitialisé avec succès");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> response = new HashMap<>();
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }




    // ----- Réinitialisation du mot de passe -----
    @GetMapping("/reset-password")
    public ResponseEntity<Void> redirectToApp(@RequestParam String token) {
        URI uri = URI.create("voyageproject://reset-password?token=" + token);
        HttpHeaders headers = new HttpHeaders(); headers.setLocation(uri);
        return new ResponseEntity<>(headers, HttpStatus.FOUND); }

    @GetMapping("/profile")
    public ResponseEntity<Client> getProfile(@RequestParam String email) {
        Client client = clientService.getProfile(email);
        return ResponseEntity.ok(client);
    }

    // Modifier profil
    @PutMapping("/profile")
    public ResponseEntity<Client> updateProfile(@RequestParam String email,
                                                @RequestBody UpdateProfileRequest request) {
        Client updated = clientService.updateProfile(email, request);
        return ResponseEntity.ok(updated);
    }

    // Changer mot de passe
    @PutMapping("/change-password")
    public ResponseEntity<String> changePassword(@RequestParam String email,
                                                 @RequestBody Map<String, String> body) {
        String newPassword = body.get("newPassword");
        clientService.changePassword(email, newPassword);
        return ResponseEntity.ok("Mot de passe changé avec succès");
    }

}
