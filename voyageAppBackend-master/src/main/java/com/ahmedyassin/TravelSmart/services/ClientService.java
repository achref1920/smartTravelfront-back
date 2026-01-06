package com.ahmedyassin.TravelSmart.services;

import com.ahmedyassin.TravelSmart.dto.UpdateProfileRequest;
import com.ahmedyassin.TravelSmart.entities.Client;
import com.ahmedyassin.TravelSmart.repositories.ClientRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;


@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    // Stockage temporaire des tokens (pour prototype, en prod utiliser DB)
    private final Map<String, String> confirmationTokens = new HashMap<>();
    private final Map<String, String> resetTokens = new HashMap<>();

    public ClientService(ClientRepository clientRepository, EmailService emailService, PasswordEncoder passwordEncoder) {
        this.clientRepository = clientRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    // ----- Inscription -----
    public Client register(Client client) {
        if(clientRepository.findByEmail(client.getEmail()).isPresent()){
            throw new RuntimeException("Email déjà utilisé");
        }

        client.setEnabled(false);
        client.setPassword(passwordEncoder.encode(client.getPassword()));
        Client saved = clientRepository.save(client);


        String token = UUID.randomUUID().toString();
        confirmationTokens.put(token, client.getEmail());

        String link = "http://192.168.100.6:8085/api/client/confirm?token=" + token;
        String text = "Bienvenue ! Cliquez ici pour activer votre compte : " + link;

        emailService.sendEmail(client.getEmail(), "Confirmer votre compte", text);
        return saved;
    }

    // ----- Confirmation du compte -----
    public boolean confirmAccount(String token) {
        String email = confirmationTokens.get(token);
        if(email == null){
            throw new RuntimeException("Token invalide ou expiré");
        }

        Client client = clientRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Client non trouvé"));

        client.setEnabled(true);
        clientRepository.save(client);

        confirmationTokens.remove(token); // supprimer le token après usage
        return true;
    }

    // ----- Mot de passe oublié -----
    public boolean forgotPassword(String email)
    {
        Client client = clientRepository.findByEmail(email) .orElseThrow(() ->
                new RuntimeException("Email non trouvé")); String token = UUID.randomUUID().toString();
                resetTokens.put(token, client.getEmail()); // ✅ Lien pour deep link Android
                String link = "http://192.168.100.6:8085/api/client/reset-password?token=" + token;
                emailService.sendEmail(email, "Réinitialiser le mot de passe", "Cliquez ici pour réinitialiser votre mot de passe : " + link);
                return true; }
    // ----- Réinitialisation du mot de passe -----
    public boolean resetPassword(String token, String newPassword) {
        String email = resetTokens.get(token);
        if(email == null)
        {
            throw new RuntimeException("Token invalide ou expiré");
        }
        Client client = clientRepository.findByEmail(email) .orElseThrow(() -> new RuntimeException("Client non trouvé"));
        client.setPassword(passwordEncoder.encode(newPassword));
        clientRepository.save(client); resetTokens.remove(token);
        return true; }

    // ----- Login -----
    public Client login(String email, String password) {
        Optional<Client> c = clientRepository.findByEmail(email);

        if (c.isEmpty()) {
            throw new RuntimeException("NO_ACCOUNT"); // Aucun compte trouvé
        }

        if (!c.get().isEnabled()) {
            throw new RuntimeException("ACCOUNT_DISABLED"); // Compte non activé
        }

        if (!passwordEncoder.matches(password, c.get().getPassword())) {
            throw new RuntimeException("INVALID_CREDENTIALS"); // Mot de passe incorrect
        }

        return c.orElse(null);
    }

    public Client getProfile(String email) {
        return clientRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Client non trouvé"));
    }

    public Client updateProfile(String email, UpdateProfileRequest request) {
        Client client = clientRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Client non trouvé"));

        client.setFirstName(request.getFirstName());
        client.setLastName(request.getLastName());
        client.setEmail(request.getEmail());
        client.setTelephone(request.getTelephone());

        return clientRepository.save(client);
    }
    public void changePassword(String email, String newPassword) {
        Client client = clientRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Client non trouvé"));
        client.setPassword(passwordEncoder.encode(newPassword));
        clientRepository.save(client);
    }

}
