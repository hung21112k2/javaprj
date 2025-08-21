package org.example.javaprj.playerindex;

import jakarta.persistence.*;
import org.example.javaprj.indexer.Indexer;
import org.example.javaprj.player.Player;

@Entity
@Table(name = "player_index")
public class PlayerIndex {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "index_id", nullable = false)
    private Indexer indexer;

    @Column(nullable = false)
    private float value;

    // getters/setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Player getPlayer() { return player; }
    public void setPlayer(Player player) { this.player = player; }
    public Indexer getIndexer() { return indexer; }
    public void setIndexer(Indexer indexer) { this.indexer = indexer; }
    public float getValue() { return value; }
    public void setValue(float value) { this.value = value; }
}

