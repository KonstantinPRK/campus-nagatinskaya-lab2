package ru.synergy.campus;

import java.util.Set;

/** Входные данные операции поиска маршрута. */
public record RouteRequest(
        String start,
        String destination,
        Set<String> blockedPoints
) {
    public RouteRequest {
        blockedPoints = blockedPoints == null ? Set.of() : Set.copyOf(blockedPoints);
    }
}
