package org.example.javaprj.player;

public record PlayerView(
        Integer id,
        String name,
        String fullName,
        String age,
        Integer indexId,
        String indexerName,
        Float indexValue
) {}
