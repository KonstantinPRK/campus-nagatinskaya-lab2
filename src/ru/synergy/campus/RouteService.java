package ru.synergy.campus;

import java.util.ArrayList;
import java.util.List;

/** Прикладной сценарий работы с точками и маршрутами. */
public final class RouteService {
    private final CampusRepository repository;
    private final RouteFinder routeFinder;

    public RouteService(CampusRepository repository, RouteFinder routeFinder) {
        if (repository == null || routeFinder == null) {
            throw new IllegalArgumentException("Компоненты сервиса не заданы");
        }
        this.repository = repository;
        this.routeFinder = routeFinder;
    }

    public List<String> listPoints() {
        return new ArrayList<>(repository.getGraph().points());
    }

    public ApiResponse<String> getPoint(String point) {
        if (point == null || point.isBlank()) {
            return ApiResponse.failure("VALIDATION_ERROR", "Идентификатор точки не задан");
        }
        if (!repository.getGraph().contains(point)) {
            return ApiResponse.failure("POINT_NOT_FOUND", "Точка отсутствует на карте");
        }
        return ApiResponse.success(point);
    }

    public RouteResult findRoute(RouteRequest request) {
        if (request == null) {
            return RouteResult.failure(
                    RouteStatus.VALIDATION_ERROR,
                    "Запрос маршрута не задан"
            );
        }
        return routeFinder.findRoute(
                repository.getGraph(),
                request.start(),
                request.destination(),
                request.blockedPoints()
        );
    }
}
