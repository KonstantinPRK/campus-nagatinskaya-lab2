package ru.synergy.campus;

/** Простой ответ учебного API без подключения веб-фреймворка. */
public record ApiResponse<T>(
        boolean successful,
        String code,
        T data,
        String message
) {
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "OK", data, "Операция выполнена");
    }

    public static <T> ApiResponse<T> failure(String code, String message) {
        return new ApiResponse<>(false, code, null, message);
    }
}
