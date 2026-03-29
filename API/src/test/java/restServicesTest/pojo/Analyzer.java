package restServicesTest.pojo;

import restServicesTest.model.ClientInfoResponse;

import javax.swing.*;
import java.util.*;
import java.util.stream.DoubleStream;

public class Analyzer {

// Дан список объектов TestRun с полями: name (String) и durationMs (long).
// Написать метод sortByDuration, который возвращает новый список,
// отсортированный по возрастанию времени выполнения (от быстрых к медленным).
// Исходный список не менять.


    String name;
    long durationMs;

    Analyzer(String name, long durationMs) {
        this.name = name;
        this.durationMs = durationMs;
    }

    public String toString() {
        return name + "(" + durationMs + "ms)";
    }


    public static List<Analyzer> sortByDuration(List<Analyzer> tests) {

        List<Analyzer> list = new ArrayList<>(tests);

        list.sort(Comparator.comparingLong(test -> test.durationMs));


        return list;
    }


    public static void main(String[] args) {
        List<Analyzer> tests = Arrays.asList(
                new Analyzer("login_test", 1500),
                new Analyzer("payment_test", 300),
                new Analyzer("logout_test", 800),
                new Analyzer("api_test", 1200)
        );

        System.out.println("Отсортированные тесты: " + sortByDuration(tests));
        // Ожидаемо: [payment_test(300ms), logout_test(800ms), api_test(1200ms), login_test(1500ms)]
    }
}



















