package ru.synergy.campus;

/** Коды результата, которые входят в контракт API. */
public enum RouteStatus {
    SUCCESS,
    GRAPH_NOT_SET,
    VALIDATION_ERROR,
    POINT_NOT_FOUND,
    SAME_POINT,
    POINT_BLOCKED,
    ROUTE_NOT_FOUND
}
