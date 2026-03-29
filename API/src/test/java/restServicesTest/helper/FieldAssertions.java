package restServicesTest.helper;
import static org.assertj.core.api.Assertions.assertThat;
import java.lang.reflect.Field;
import java.util.Arrays;

public class FieldAssertions {
    public static void assertFieldsNotNull(Object target, String... fieldNames) {
        Arrays.stream(fieldNames).forEach(fieldName -> {
            try {
                Field field = target.getClass().getDeclaredField(fieldName);
                field.setAccessible(true);
                Object value = field.get(target);
                assertThat(value)
                        .as("Поле '%s' не должно быть null", fieldName)
                        .isNotNull();
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new AssertionError("Поле не найдено: " + fieldName, e);
            }
        });
    }
}
