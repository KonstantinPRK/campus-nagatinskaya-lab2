package ru.synergy.campus;

import java.util.List;

/** Результат поиска: найденный путь или текст ошибки. */
public final class RouteResult {
    private final RouteStatus status;
    private final List<String> route;
    private final String message;

    private RouteResult(RouteStatus status, List<String> route, String message) {
        this.status = status;
        this.route = List.copyOf(route);
        this.message = message;
    }

    public static RouteResult success(List<String> route) {
        return new RouteResult(RouteStatus.SUCCESS, route, "Маршрут найден");
    }

    public static RouteResult failure(RouteStatus status, String message) {
        if (status == RouteStatus.SUCCESS) {
            throw new IllegalArgumentException("Для ошибки нужен ошибочный статус");
        }
        return new RouteResult(status, List.of(), message);
    }

    public boolean isSuccessful() {
        return status == RouteStatus.SUCCESS;
    }

    public RouteStatus getStatus() {
        return status;
    }

    public List<String> getRoute() {
        return route;
    }

    public String getMessage() {
        return message;
    }
}
