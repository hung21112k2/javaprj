// org/example/javaprj/indexer/IndexerController.java
package org.example.javaprj.indexer;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/indexers")
public class IndexerController {
    private final IndexerRepository repo;
    public IndexerController(IndexerRepository repo){ this.repo = repo; }

    @GetMapping public List<Indexer> all(){ return repo.findAll(); }
}
