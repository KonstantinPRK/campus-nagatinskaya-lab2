package ru.synergy.campus;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Set;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        int status = run(args, System.in, System.out, System.err);
        if (status != 0) System.exit(status);
    }

    static int run(String[] args, InputStream input, PrintStream output, PrintStream errors) {
        if (args.length == 1 && "--help".equals(args[0])) {
            printUsage(output);
            return 0;
        }
        boolean demoMode = args.length == 1 && "--demo".equals(args[0]);
        if (args.length > 0 && !demoMode) {
            errors.println("Неизвестные параметры запуска.");
            printUsage(errors);
            return 2;
        }
        CampusRepository repository = InMemoryCampusRepository.createNagatinskayaDemo();
        RouteService service = new RouteService(repository, new RouteFinder());
        RouteController controller = new RouteController(service);
        RouteFormatter formatter = new RouteFormatter();

        output.println("Навигатор кампуса «Нагатинская»");
        if (demoMode) {
            demo(controller, formatter, output);
            return 0;
        }
        BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
        try {
            new RouteConsole(controller, formatter, reader, output).run();
            return 0;
        } catch (IOException ignored) {
            errors.println("Не удалось прочитать ввод. Сеанс завершён.");
            return 1;
        }
    }

    private static void printUsage(PrintStream output) {
        output.println("Без параметров — выбрать маршрут; --demo — три примера; --help — справка.");
    }

    private static void demo(RouteController controller, RouteFormatter formatter, PrintStream output) {
        output.println("Доступно точек: " + controller.listPoints().data().size());

        output.println(formatter.format(
                "Успешный запрос POST /api/routes/search",
                controller.searchRoute(new RouteRequest(
                        "Вход", "Кабинет 830", Set.of()
                ))
        ));

        output.println(formatter.format(
                "Маршрут при закрытом лифте",
                controller.searchRoute(new RouteRequest(
                        "Вход",
                        "Кабинет 830",
                        Set.of("Лифт 1 этажа", "Лифт 7 этажа", "Лифт 8 этажа")
                ))
        ));

        output.println(formatter.format(
                "Ошибочный запрос POST /api/routes/search",
                controller.searchRoute(new RouteRequest(
                        "Вход", "Аудитория 999", Set.of()
                ))
        ));
    }
}
