package ru.synergy.campus;

import java.util.List;

/** Точка входа учебного API. */
public final class RouteController {
    private final RouteService service;

    public RouteController(RouteService service) {
        if (service == null) {
            throw new IllegalArgumentException("Сервис маршрутов не задан");
        }
        this.service = service;
    }

    /** Соответствует GET /api/points. */
    public ApiResponse<List<String>> listPoints() {
        return ApiResponse.success(service.listPoints());
    }

    /** Соответствует GET /api/points/{id}. */
    public ApiResponse<String> getPoint(String point) {
        return service.getPoint(point);
    }

    /** Соответствует POST /api/routes/search. */
    public ApiResponse<List<String>> searchRoute(RouteRequest request) {
        RouteResult result = service.findRoute(request);
        if (result.isSuccessful()) {
            return ApiResponse.success(result.getRoute());
        }
        return ApiResponse.failure(result.getStatus().name(), result.getMessage());
    }
}
