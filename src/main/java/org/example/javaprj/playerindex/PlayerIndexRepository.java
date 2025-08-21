// org/example/javaprj/playerindex/PlayerIndexRepository.java
package org.example.javaprj.playerindex;
import org.example.javaprj.indexer.Indexer;
import org.example.javaprj.player.Player;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PlayerIndexRepository extends JpaRepository<PlayerIndex, Integer> {
    Optional<PlayerIndex> findByPlayerAndIndexer(Player p, Indexer i);
}
