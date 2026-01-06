package com.ahmedyassin.TravelSmart.services;

import com.ahmedyassin.TravelSmart.entities.Activity;
import com.ahmedyassin.TravelSmart.entities.Circuit;
import com.ahmedyassin.TravelSmart.entities.Etape;
import com.ahmedyassin.TravelSmart.entities.Hotel;
import com.ahmedyassin.TravelSmart.repositories.ActivityRepository;
import com.ahmedyassin.TravelSmart.repositories.CircuitRepository;
import com.ahmedyassin.TravelSmart.repositories.EtapeRepository;
import com.ahmedyassin.TravelSmart.repositories.HotelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CircuitService {
    private final CircuitRepository circuitRepository;
    private final HotelRepository hotelRepository;
    private final ActivityRepository activityRepository;
    private final EtapeRepository etapeRepository;

    @Transactional
    public Circuit create(Circuit c) {
        // Handle etapes - set circuit reference
        if (c.getEtapes() != null) {
            for (Etape etape : c.getEtapes()) {
                etape.setCircuit(c);
            }
        }
        return circuitRepository.save(c);
    }

    @Transactional
    public Circuit update(UUID id, Circuit updates) {
        Circuit existing = circuitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Circuit not found"));
        
        existing.setTitle(updates.getTitle());
        existing.setDescription(updates.getDescription());
        existing.setDuree(updates.getDuree());
        existing.setPrix(updates.getPrix());
        existing.setImageUrl(updates.getImageUrl());
        existing.setDifficulty(updates.getDifficulty());
        existing.setMaxParticipants(updates.getMaxParticipants());
        
        // Update etapes - clear and re-add
        if (updates.getEtapes() != null) {
            existing.getEtapes().clear();
            for (Etape etape : updates.getEtapes()) {
                etape.setCircuit(existing);
                existing.getEtapes().add(etape);
            }
        }
        
        // Update hotels
        if (updates.getHotels() != null) {
            existing.setHotels(updates.getHotels());
        }
        
        // Update activities
        if (updates.getActivities() != null) {
            existing.setActivities(updates.getActivities());
        }
        
        return circuitRepository.save(existing);
    }

    public Optional<Circuit> findById(UUID id) {
        return circuitRepository.findById(id);
    }

    public List<Circuit> findAll() {
        return circuitRepository.findAll();
    }

    @Transactional
    public void delete(UUID id) {
        circuitRepository.deleteById(id);
    }

    // Etape management
    @Transactional
    public Circuit addEtape(UUID circuitId, Etape etape) {
        Circuit circuit = circuitRepository.findById(circuitId)
                .orElseThrow(() -> new RuntimeException("Circuit not found"));
        etape.setCircuit(circuit);
        if (etape.getOrdre() == null) {
            etape.setOrdre(circuit.getEtapes().size() + 1);
        }
        circuit.getEtapes().add(etape);
        return circuitRepository.save(circuit);
    }

    @Transactional
    public Circuit updateEtape(UUID circuitId, UUID etapeId, Etape updates) {
        Circuit circuit = circuitRepository.findById(circuitId)
                .orElseThrow(() -> new RuntimeException("Circuit not found"));
        
        Etape existing = circuit.getEtapes().stream()
                .filter(e -> e.getId().equals(etapeId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Etape not found"));
        
        existing.setOrdre(updates.getOrdre());
        existing.setLieu(updates.getLieu());
        existing.setDescription(updates.getDescription());
        existing.setDureeJours(updates.getDureeJours());
        existing.setHotel(updates.getHotel());
        
        return circuitRepository.save(circuit);
    }

    @Transactional
    public Circuit removeEtape(UUID circuitId, UUID etapeId) {
        Circuit circuit = circuitRepository.findById(circuitId)
                .orElseThrow(() -> new RuntimeException("Circuit not found"));
        circuit.getEtapes().removeIf(e -> e.getId().equals(etapeId));
        return circuitRepository.save(circuit);
    }

    public List<Etape> getEtapes(UUID circuitId) {
        return etapeRepository.findByCircuitIdOrderByOrdreAsc(circuitId);
    }

    // Hotel association
    @Transactional
    public Circuit addHotel(UUID circuitId, UUID hotelId) {
        Circuit circuit = circuitRepository.findById(circuitId)
                .orElseThrow(() -> new RuntimeException("Circuit not found"));
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new RuntimeException("Hotel not found"));
        if (!circuit.getHotels().contains(hotel)) {
            circuit.getHotels().add(hotel);
        }
        return circuitRepository.save(circuit);
    }

    @Transactional
    public Circuit removeHotel(UUID circuitId, UUID hotelId) {
        Circuit circuit = circuitRepository.findById(circuitId)
                .orElseThrow(() -> new RuntimeException("Circuit not found"));
        circuit.getHotels().removeIf(h -> h.getId().equals(hotelId));
        return circuitRepository.save(circuit);
    }

    @Transactional
    public Circuit setHotels(UUID circuitId, List<UUID> hotelIds) {
        Circuit circuit = circuitRepository.findById(circuitId)
                .orElseThrow(() -> new RuntimeException("Circuit not found"));
        List<Hotel> hotels = hotelRepository.findAllById(hotelIds);
        circuit.setHotels(hotels);
        return circuitRepository.save(circuit);
    }

    // Activity association
    @Transactional
    public Circuit addActivity(UUID circuitId, UUID activityId) {
        Circuit circuit = circuitRepository.findById(circuitId)
                .orElseThrow(() -> new RuntimeException("Circuit not found"));
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("Activity not found"));
        if (!circuit.getActivities().contains(activity)) {
            circuit.getActivities().add(activity);
        }
        return circuitRepository.save(circuit);
    }

    @Transactional
    public Circuit removeActivity(UUID circuitId, UUID activityId) {
        Circuit circuit = circuitRepository.findById(circuitId)
                .orElseThrow(() -> new RuntimeException("Circuit not found"));
        circuit.getActivities().removeIf(a -> a.getId().equals(activityId));
        return circuitRepository.save(circuit);
    }

    @Transactional
    public Circuit setActivities(UUID circuitId, List<UUID> activityIds) {
        Circuit circuit = circuitRepository.findById(circuitId)
                .orElseThrow(() -> new RuntimeException("Circuit not found"));
        List<Activity> activities = activityRepository.findAllById(activityIds);
        circuit.setActivities(activities);
        return circuitRepository.save(circuit);
    }
}

