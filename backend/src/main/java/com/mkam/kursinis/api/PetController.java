package com.mkam.kursinis.api;

import com.mkam.kursinis.api.dto.PetRequest;
import com.mkam.kursinis.api.dto.PetResponse;
import com.mkam.kursinis.model.Pet;
import com.mkam.kursinis.model.User;
import com.mkam.kursinis.service.PetService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/pets")
public class PetController {
    private final PetService pets = new PetService();
    private final SessionTokens tokens;

    public PetController(SessionTokens tokens) {
        this.tokens = tokens;
    }

    @GetMapping
    public List<PetResponse> list(@RequestHeader(name = "Authorization", required = false) String token) {
        List<PetResponse> result = new ArrayList<>();
        for (Pet pet : pets.mine(tokens.currentUser(token))) result.add(PetResponse.from(pet));
        return result;
    }

    @GetMapping("/{id}")
    public PetResponse get(@RequestHeader(name = "Authorization", required = false) String token, @PathVariable("id") Long id) {
        return PetResponse.from(pets.find(tokens.currentUser(token), id));
    }

    @PostMapping
    public ResponseEntity<PetResponse> create(@RequestHeader(name = "Authorization", required = false) String token,
                                              @RequestBody PetRequest request) {
        Pet pet = new Pet();
        request.applyTo(pet);
        Pet saved = pets.save(tokens.currentUser(token), pet);
        return ResponseEntity.created(URI.create("/api/pets/" + saved.getId())).body(PetResponse.from(saved));
    }

    @PutMapping("/{id}")
    public PetResponse update(@RequestHeader(name = "Authorization", required = false) String token,
                              @PathVariable("id") Long id, @RequestBody PetRequest request) {
        User user = tokens.currentUser(token);
        Pet pet = pets.find(user, id);
        request.applyTo(pet);
        return PetResponse.from(pets.save(user, pet));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@RequestHeader(name = "Authorization", required = false) String token,
                                       @PathVariable("id") Long id) {
        pets.delete(tokens.currentUser(token), id);
        return ResponseEntity.noContent().build();
    }
}
