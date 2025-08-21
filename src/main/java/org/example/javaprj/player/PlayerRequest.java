package org.example.javaprj.player;

public record PlayerRequest(
        String name,
        String fullName,
        String age,       // string, sẽ parse và validate ở Service
        Integer indexId,
        Float indexValue
) {}
