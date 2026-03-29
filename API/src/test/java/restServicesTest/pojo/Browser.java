package restServicesTest.pojo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Browser {

    public static List<String> browser() {
        List<String> browsers = List.of("Chrome",
                "Firefox",
                "Chrome",
                "Safari",
                "Chrome",
                "Firefox",
                "Edge");
        return browsers;
    }

    public static Map<String, Integer> countBrowser(List<String> browsers) {
        Map<String, Integer> result = new HashMap<>();
        for (String browser : browsers) {
            result.put(browser, result.getOrDefault(browser, 0) + 1);
        }
        return result;
    }

    public static void main(String[] args) {
        List<String> browser = browser();
        Map<String, Integer> result = countBrowser(browser);
        System.out.println(result);
    }
}
