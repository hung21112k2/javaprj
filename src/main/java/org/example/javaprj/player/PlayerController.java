// org/example/javaprj/player/PlayerController.java
package org.example.javaprj.player;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/players")
public class PlayerController {
    private final PlayerService service;
    public PlayerController(PlayerService s){ this.service = s; }

    @GetMapping public List<PlayerView> list(){ return service.findAll(); }
    @GetMapping("/{id}") public PlayerView one(@PathVariable Integer id){ return service.findOne(id); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public PlayerView create(@RequestBody PlayerRequest req){ return service.create(req); }

    @PutMapping("/{id}")
    public PlayerView update(@PathVariable Integer id, @RequestBody PlayerRequest req){ return service.update(id, req); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id){ service.delete(id); }
}
