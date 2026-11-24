package ru.synergy.campus;

import java.util.Set;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        CampusRepository repository = InMemoryCampusRepository.createNagatinskayaDemo();
        RouteService service = new RouteService(repository, new RouteFinder());
        RouteController controller = new RouteController(service);
        RouteFormatter formatter = new RouteFormatter();

        System.out.println("Навигатор кампуса «Нагатинская»");
        System.out.println("Доступно точек: " + controller.listPoints().data().size());

        System.out.println(formatter.format(
                "Успешный запрос POST /api/routes/search",
                controller.searchRoute(new RouteRequest(
                        "Вход", "Кабинет 830", Set.of()
                ))
        ));

        System.out.println(formatter.format(
                "Маршрут при закрытом лифте",
                controller.searchRoute(new RouteRequest(
                        "Вход",
                        "Кабинет 830",
                        Set.of("Лифт 1 этажа", "Лифт 7 этажа", "Лифт 8 этажа")
                ))
        ));

        System.out.println(formatter.format(
                "Ошибочный запрос POST /api/routes/search",
                controller.searchRoute(new RouteRequest(
                        "Вход", "Аудитория 999", Set.of()
                ))
        ));
    }
}
