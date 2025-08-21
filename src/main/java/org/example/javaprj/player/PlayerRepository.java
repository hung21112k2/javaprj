// org/example/javaprj/player/PlayerRepository.java
package org.example.javaprj.player;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PlayerRepository extends JpaRepository<Player, Integer> {}
