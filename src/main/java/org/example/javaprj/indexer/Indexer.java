package org.example.javaprj.indexer;

import jakarta.persistence.*;

@Entity
@Table(name = "indexer")
public class Indexer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "index_id")
    private Integer id;

    private String name;
    private float valueMin;
    private float valueMax;

    // getters/setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public float getValueMin() { return valueMin; }
    public void setValueMin(float valueMin) { this.valueMin = valueMin; }
    public float getValueMax() { return valueMax; }
    public void setValueMax(float valueMax) { this.valueMax = valueMax; }
}

