package ru.synergy.campus;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Выбор точек карты и временных закрытий для одного запроса. */
final class RouteConsole {
    private final RouteController controller;
    private final RouteFormatter formatter;
    private final BufferedReader input;
    private final PrintStream output;

    RouteConsole(RouteController controller, RouteFormatter formatter, BufferedReader input, PrintStream output) {
        this.controller = controller;
        this.formatter = formatter;
        this.input = input;
        this.output = output;
    }

    void run() throws IOException {
        List<String> points = controller.listPoints().data();
        if (points.isEmpty()) {
            output.println("На карте пока нет точек для выбора.");
            return;
        }
        output.println("Доступно точек: " + points.size());
        for (int i = 0; i < points.size(); i++) {
            output.println((i + 1) + ". " + points.get(i));
        }
        output.println("После результата можно выбрать новый маршрут. Для выхода введите q.");
        while (true) {
            String start = readPoint("Начало — введите номер точки:", points);
            if (start == null) return;
            String destination = readPoint("Назначение — введите номер точки:", points);
            if (destination == null) return;
            Set<String> blocked = readBlocked(points);
            if (blocked == null) return;

            var response = controller.searchRoute(new RouteRequest(start, destination, blocked));
            output.println(formatter.format(start + " → " + destination, response));
        }
    }

    private String readPoint(String prompt, List<String> points) throws IOException {
        while (true) {
            String line = readLine(prompt);
            if (line == null) return null;
            String point = pointByNumber(line, points);
            if (point != null) return point;
            output.println("Введите целый номер от 1 до " + points.size() + ".");
        }
    }

    private Set<String> readBlocked(List<String> points) throws IOException {
        while (true) {
            String line = readLine("Закрытые точки — номера через запятую; Enter, если закрытий нет:");
            if (line == null) return null;
            if (line.isEmpty()) return Set.of();
            Set<String> blocked = parseBlocked(line, points);
            if (blocked != null) return blocked;
            output.println("Неверный список. Введите номера от 1 до " + points.size() + " через запятую.");
        }
    }

    private static Set<String> parseBlocked(String line, List<String> points) {
        Set<String> blocked = new HashSet<>();
        for (String token : line.split(",", -1)) {
            String point = pointByNumber(token.strip(), points);
            if (point == null) return null;
            blocked.add(point);
        }
        return blocked;
    }

    private static String pointByNumber(String value, List<String> points) {
        try {
            int number = Integer.parseInt(value);
            return number >= 1 && number <= points.size() ? points.get(number - 1) : null;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private String readLine(String prompt) throws IOException {
        output.println(prompt);
        String line = input.readLine();
        if (line == null || "q".equalsIgnoreCase(line.strip())) {
            output.println("Сеанс завершён.");
            return null;
        }
        return line.strip();
    }
}
