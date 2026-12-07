import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import ru.synergy.campus.*;

/** Запуск из каталога сборки: java -cp out Lab4Checks cases.json. */
public final class Lab4Checks {
    record Case(String id, String type, String requirement, RouteController api,
                RouteRequest request, ApiResponse<List<String>> expected) {}

    static RouteController controller(CampusGraph graph) {
        return new RouteController(new RouteService(new InMemoryCampusRepository(graph), new RouteFinder()));
    }

    static RouteRequest request(String from, String to, String... blocked) {
        return new RouteRequest(from, to, Set.of(blocked));
    }

    static ApiResponse<List<String>> ok(String... path) {
        return new ApiResponse<>(true, "OK", List.of(path), "Операция выполнена");
    }

    static ApiResponse<List<String>> error(String code, String message) {
        return new ApiResponse<>(false, code, null, message);
    }

    static List<Case> cases() {
        RouteController campus = controller(CampusGraph.createNagatinskayaDemo());
        CampusGraph graph = new CampusGraph();
        graph.connect("A", "B"); graph.connect("B", "D");
        graph.connect("A", "C"); graph.connect("C", "D");
        RouteController diamond = controller(graph);
        String p = "Позитивный", n = "Негативный", b = "Граничный";
        String route = "ФТ-04, ФТ-05", closure = "ЛР2, US-05";
        String in = "Вход", hall = "Холл 1 этажа", room = "Кабинет 830";
        String e1 = "Лифт 1 этажа", e7 = "Лифт 7 этажа", e8 = "Лифт 8 этажа", c8 = "Коридор 8 этажа";
        return List.of(
            new Case("TC-01", p, route, campus, request("Столовая", in), ok("Столовая", hall, in)),
            new Case("TC-02", p, route, campus, request(in, room), ok(in, hall, e1, e8, c8, room)),
            new Case("TC-03", p, route + "; " + closure, campus, request(in, room, e1, e7, e8),
                ok(in, hall, "Лестница 1 этажа", "Лестница 2 этажа", "Лестница 3 этажа", "Лестница 4 этажа",
                    "Лестница 5 этажа", "Лестница 6 этажа", "Лестница 7 этажа", "Лестница 8 этажа", c8, room)),
            new Case("TC-04", p, route, campus, request(room, in), ok(room, c8, e8, e1, hall, in)),
            new Case("TC-05", n, "ФТ-03; контракт searchRoute", campus, null,
                error("VALIDATION_ERROR", "Запрос маршрута не задан")),
            new Case("TC-06", n, "ФТ-03", campus, request(in, "   "),
                error("VALIDATION_ERROR", "Необходимо выбрать обе точки маршрута")),
            new Case("TC-07", n, "ЛР2, требование 2", campus, request(in, "Аудитория 999"),
                error("POINT_NOT_FOUND", "Одна из выбранных точек отсутствует на карте")),
            new Case("TC-08", n, closure, campus, request(in, room, room),
                error("POINT_BLOCKED", "Начальная или конечная точка временно недоступна")),
            new Case("TC-09", b, "ФТ-03", campus, request(in, in),
                error("SAME_POINT", "Начальная и конечная точки совпадают")),
            new Case("TC-10", b, route, campus, request(in, hall), ok(in, hall)),
            new Case("TC-11", b, "ФТ-04; " + closure, diamond, request("A", "D", "B"), ok("A", "C", "D")),
            new Case("TC-12", b, "ФТ-06; " + closure, diamond, request("A", "D", "B", "C"),
                error("ROUTE_NOT_FOUND", "Маршрут между выбранными точками не найден"))
        );
    }

    static String quote(String text) {
        return "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t") + "\"";
    }

    static String json(ApiResponse<List<String>> result) {
        if (result == null) return "null";
        String data = result.data() == null ? "null" :
                "[" + String.join(", ", result.data().stream().map(Lab4Checks::quote).toList()) + "]";
        return "{\"successful\":" + result.successful() + ",\"code\":" + quote(result.code()) +
                ",\"data\":" + data + ",\"message\":" + quote(result.message()) + "}";
    }

    static String input(RouteRequest r) {
        if (r == null) return "Запрос = null.";
        String target = r.destination().isBlank() ? "строка из трёх пробелов" : r.destination();
        String blocked = String.join(", ", r.blockedPoints().stream().sorted().toList());
        return r.start() + " → " + target + (blocked.isEmpty() ? "; без закрытий." : "; закрыты: " + blocked + ".");
    }

    public static void main(String[] args) throws Exception {
        List<String> rows = new ArrayList<>();
        int passed = 0;
        for (Case test : cases()) {
            ApiResponse<List<String>> actual = test.api().searchRoute(test.request());
            boolean equal = test.expected().equals(actual);
            if (equal) passed++;
            String status = equal ? "Пройден" : "Не пройден";
            System.out.printf("%s | %s | %s%n", test.id(), status, json(actual));
            rows.add("{\"id\":" + quote(test.id()) + ",\"type\":" + quote(test.type()) +
                    ",\"requirement\":" + quote(test.requirement()) + ",\"input\":" + quote(input(test.request())) +
                    ",\"expected\":" + json(test.expected()) + ",\"actual\":" + json(actual) +
                    ",\"status\":" + quote(status) + ",\"steps\":\"Вызвать searchRoute и сравнить четыре поля ответа.\"}");
        }
        Files.writeString(Path.of(args[0]), "[\n" + String.join(",\n", rows) + "\n]\n");
        System.out.printf("Пройдено %d из %d.%n", passed, rows.size());
        if (passed != rows.size()) throw new AssertionError("Есть несовпадения.");
    }
}
