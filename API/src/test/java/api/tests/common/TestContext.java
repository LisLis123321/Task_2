package api.Test.common;

import java.util.Map;

public class TestContext {

    /**
     * Хранилище общего состояния для E2E тестов.
     * Позволяет передавать cookies и токены между разными тестовыми классами.
     */

    public static Map<String, String> cookies;
    public static String esiaUrl;
    public static String code;
    public static String state;
    public static Map<String, String> esiaCookies;

    public static void clear() {
        cookies = null;
        esiaUrl = null;
        code = null;
        state = null;
        esiaCookies = null;
    }
}

