package ru.synergy.campus;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class RouteConsoleTest {
    private RouteConsoleTest() {
    }

    public static void main(String[] args) throws IOException {
        canChooseEveryListedPoint();
        printsSameFloorRoute();
        retriesOnlyInvalidFields();
        closureAppliesToOneRequest();
        reportsRouteErrorsAndContinues();
        quitsAtAnyPrompt();
        runsOriginalDemo();
        reportsUnknownOptions();
        handlesReadFailure();
        System.out.println("Проверки консоли успешно выполнены: 9 из 9");
    }

    private static void canChooseEveryListedPoint() throws IOException {
        List<String> points = new ArrayList<>(CampusGraph.createNagatinskayaDemo().points());
        StringBuilder input = new StringBuilder();
        StringBuilder menu = new StringBuilder("Доступно точек: " + points.size() + "\n");
        for (int i = 0; i < points.size(); i++) {
            menu.append(i + 1).append(". ").append(points.get(i)).append('\n');
            input.append("1\n").append(i + 1).append("\n\n");
        }
        String output = run(input.append("q\n").toString());
        check(count(output, menu.toString()) == 1, "Все доступные точки должны быть пронумерованы один раз.");
        for (int i = 0; i < points.size(); i++) {
            String code = i == 0 ? "SAME_POINT" : "OK";
            check(output.contains("Вход → " + points.get(i) + "\nКод: " + code + "\n"),
                    "Номер не привёл к ожидаемой точке: " + (i + 1));
        }
    }

    private static void printsSameFloorRoute() throws IOException {
        String output = run("3\n1\n\nq\n");
        check(output.contains(success("Столовая", "Холл 1 этажа", "Вход")),
                "Маршрут должен содержать выбранные точки и холл в правильном порядке.");
    }

    private static void retriesOnlyInvalidFields() throws IOException {
        String output = run("буква\n0\n99999999999999\n3\n20\n\n1\n2,xyz\n2,,4\n2,\n\nq\n");
        check(count(output, "Введите целый номер от 1 до 19.") == 5, "Некорректные номера начала и назначения.");
        check(count(output, "Неверный список.") == 3, "Неверный список закрытий должен запрашиваться заново.");
        check(count(output, "Код:") == 1 && output.contains(success("Столовая", "Холл 1 этажа", "Вход")),
                "Частично введённые закрытия должны отбрасываться; начало и назначение должны сохраняться.");
    }

    private static void closureAppliesToOneRequest() throws IOException {
        String output = run("1\n19\n 4, 6, 7, 4 \n1\n19\n\nq\n");
        List<String> stairs = new ArrayList<>(List.of("Вход", "Холл 1 этажа"));
        for (int floor = 1; floor <= 8; floor++) {
            stairs.add("Лестница " + floor + " этажа");
        }
        stairs.add("Коридор 8 этажа");
        stairs.add("Кабинет 830");
        String detour = success(stairs.toArray(String[]::new));
        String lift = success("Вход", "Холл 1 этажа", "Лифт 1 этажа", "Лифт 8 этажа", "Коридор 8 этажа", "Кабинет 830");
        check(output.contains(detour) && output.indexOf(lift) > output.indexOf(detour),
                "После обхода по лестнице в новом запросе снова должен быть доступен лифт.");
    }

    private static void reportsRouteErrorsAndContinues() throws IOException {
        String output = run("1\n1\n\n1\n19\n19\n1\n19\n4,5\nq\n");
        check(output.contains("Код: SAME_POINT\nНачальная и конечная точки совпадают"),
                "Ожидался отказ при совпадающих точках.");
        check(output.contains("Код: POINT_BLOCKED\nНачальная или конечная точка временно недоступна"),
                "Ожидался отказ при закрытом назначении.");
        check(output.contains("Код: ROUTE_NOT_FOUND\nМаршрут между выбранными точками не найден"),
                "Ожидался отказ при двух перекрытых переходах.");
    }

    private static void quitsAtAnyPrompt() throws IOException {
        for (String partial : List.of("", "1\n", "1\n19\n")) {
            for (String ending : List.of("", " Q \n")) {
                String output = run(partial + ending);
                check(output.endsWith("Сеанс завершён.\n") && !output.contains("Код:"),
                        "При q и EOF нельзя отправлять незавершённый запрос.");
            }
        }
    }

    private static void runsOriginalDemo() throws IOException {
        String output = run("", "--demo");
        check(count(output, "Код: OK") == 2 && count(output, "Код: POINT_NOT_FOUND") == 1,
                "Демонстрация должна выполнить два успешных запроса и один ошибочный.");
        check(output.contains("4. Лифт 8 этажа") && output.contains("10. Лестница 8 этажа")
                        && !output.contains("введите номер точки"),
                "В демонстрации должны оставаться маршрут через лифт и обход по лестнице.");
    }

    private static void reportsUnknownOptions() throws IOException {
        String help = run("", "--help");
        check(help.contains("--demo") && !help.contains("Доступно точек:"),
                "Справка должна завершиться без запуска сценария.");
        var buffer = new ByteArrayOutputStream();
        try (PrintStream errors = new PrintStream(buffer, true, StandardCharsets.UTF_8);
             PrintStream output = new PrintStream(OutputStream.nullOutputStream())) {
            int status = Main.run(new String[]{"--unknown"}, InputStream.nullInputStream(), output, errors);
            check(status == 2 && buffer.toString(StandardCharsets.UTF_8).contains("Неизвестные параметры"),
                    "Неизвестный параметр должен дать код 2 и пояснение в потоке ошибок.");
        }
    }

    private static void handlesReadFailure() {
        InputStream brokenInput = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("Служебное сообщение источника");
            }
        };
        var buffer = new ByteArrayOutputStream();
        try (PrintStream errors = new PrintStream(buffer, true, StandardCharsets.UTF_8);
             PrintStream output = new PrintStream(OutputStream.nullOutputStream())) {
            int status = Main.run(new String[0], brokenInput, output, errors);
            String message = buffer.toString(StandardCharsets.UTF_8).strip();
            check(status == 1 && message.equals("Не удалось прочитать ввод. Сеанс завершён."),
                    "Ошибка чтения должна завершить процесс без вывода технических подробностей.");
        }
    }

    private static String success(String... points) {
        StringBuilder result = new StringBuilder(points[0] + " → " + points[points.length - 1]
                + "\nКод: OK\nМаршрут найден\n");
        for (int i = 0; i < points.length; i++) {
            result.append(i + 1).append(". ").append(points[i]).append('\n');
        }
        return result.append("Начало — введите номер точки:").toString();
    }

    private static String run(String text, String... args) throws IOException {
        var input = new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
        var buffer = new ByteArrayOutputStream();
        try (PrintStream output = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            int status = Main.run(args, input, output, output);
            check(status == 0, "Ожидалось штатное завершение.");
        }
        return buffer.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    private static int count(String text, String fragment) {
        return (text.length() - text.replace(fragment, "").length()) / fragment.length();
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
