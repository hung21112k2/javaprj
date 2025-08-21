package org.example.javaprj.player;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.example.javaprj.indexer.Indexer;

@Entity
@Table(name = "player")
public class Player {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "player_id")
    private Integer id;

    @NotBlank
    @Column(nullable = false, length = 64)
    private String name;

    @NotBlank
    @Column(name = "full_name", nullable = false, length = 128)
    private String fullName;

    // Theo đề: age là VARCHAR(10) -> mình giữ String, sẽ validate dạng số ở Service
    @Column(nullable = false, length = 10)
    private String age;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "index_id", nullable = false)
    private Indexer indexer;

    // getters/setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getAge() { return age; }
    public void setAge(String age) { this.age = age; }
    public Indexer getIndexer() { return indexer; }
    public void setIndexer(Indexer indexer) { this.indexer = indexer; }
}
