package ru.synergy.campus;

import java.util.Set;

public final class RouteControllerTest {
    private RouteControllerTest() {
    }

    public static void main(String[] args) {
        RouteController controller = new RouteController(new RouteService(
                InMemoryCampusRepository.createNagatinskayaDemo(),
                new RouteFinder()
        ));

        check(controller.listPoints().successful(), "Список точек должен быть доступен");
        check(
                controller.listPoints().data().contains("Кабинет 830"),
                "Список должен содержать кабинет 830"
        );
        check(
                controller.getPoint("Аудитория 801").successful(),
                "Существующая точка должна возвращаться"
        );
        check(
                "POINT_NOT_FOUND".equals(controller.getPoint("Аудитория 999").code()),
                "Неизвестная точка должна вернуть POINT_NOT_FOUND"
        );

        ApiResponse<?> route = controller.searchRoute(new RouteRequest(
                "Вход", "Кабинет 830", Set.of()
        ));
        check(route.successful(), "API должно вернуть найденный маршрут");

        ApiResponse<?> noRoute = controller.searchRoute(new RouteRequest(
                "Вход",
                "Кабинет 830",
                Set.of("Лифт 1 этажа", "Лестница 1 этажа")
        ));
        check(
                "ROUTE_NOT_FOUND".equals(noRoute.code()),
                "Разорванный граф должен вернуть ROUTE_NOT_FOUND"
        );

        System.out.println("Проверки API успешно выполнены: 6 из 6");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
