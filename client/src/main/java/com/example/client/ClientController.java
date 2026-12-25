package com.example.client;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController
@RequestMapping("/clients")
public class ClientController {
    private final ClientRepository repository;
    public ClientController(ClientRepository repository) { this.repository = repository; }
    @GetMapping public List<Client> all() { return repository.findAll(); }
    @GetMapping("/{id}") public Client one(@PathVariable Long id) { return find(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Client create(@Valid @RequestBody Client client) { client.setId(null); return repository.save(client); }
    @PutMapping("/{id}") public Client update(@PathVariable Long id, @Valid @RequestBody Client client) {
        find(id); client.setId(id); return repository.save(client);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { repository.delete(find(id)); }
    private Client find(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable"));
    }
}
