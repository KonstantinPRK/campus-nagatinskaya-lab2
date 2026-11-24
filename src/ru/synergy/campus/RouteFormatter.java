package ru.synergy.campus;

import java.util.List;

/** Подготавливает ответ API для консольного интерфейса. */
public final class RouteFormatter {

    public String format(String title, ApiResponse<List<String>> response) {
        StringBuilder output = new StringBuilder();
        output.append("\n").append(title).append("\n");
        output.append("Код: ").append(response.code()).append("\n");

        if (!response.successful()) {
            return output.append(response.message()).toString();
        }

        List<String> route = response.data();
        output.append("Маршрут найден\n");
        for (int step = 0; step < route.size(); step++) {
            output.append(step + 1).append(". ").append(route.get(step)).append("\n");
        }
        return output.toString().stripTrailing();
    }
}
