package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonStandardSetter_10_STest {

    // Simple POJO used only for the class argument of the method under test
    private static class Sample {
        private String myField;
    }

    /**
     * Verifies that {@code ReadOptionsBuilder.addPermanentNonStandardSetter(Class, String, String)}
     * stores the supplied mapping in the resulting {@link ReadOptions} instance.
     */
    @Test
    public void testAddPermanentNonStandardSetter() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> targetClass = Sample.class;
        String fieldName = "myField";
        String alias = "myAlias";

        // Act
        builder.addPermanentNonStandardSetter(targetClass, fieldName, alias);
        ReadOptions options = builder.build();

        // Assert – use reflection to reach the private map inside ReadOptions
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> nonStandardSetters =
                (Map<Class<?>, Map<String, String>>) getPrivateField(options,
                        // the field name changed in newer versions of json‑io;
                        // try the old name first, then the new one.
                        "nonStandardSetters", "permanentNonStandardSetters");

        assertNotNull("The non‑standard setters map should not be null", nonStandardSetters);
        Map<String, String> classMap = nonStandardSetters.get(targetClass);
        assertNotNull("A map for the target class should be present", classMap);
        assertEquals("The alias stored for the field is incorrect", alias, classMap.get(fieldName));
    }

    /**
     * Utility that extracts a private field value via reflection.
     * Tries each of the supplied possible field names until one is found.
     *
     * @param target the object containing the field
     * @param possibleNames possible field names (in order of preference)
     * @return the field value
     * @throws Exception if none of the fields can be accessed
     */
    private static Object getPrivateField(Object target, String... possibleNames) throws Exception {
        Class<?> clazz = target.getClass();
        for (String name : possibleNames) {
            try {
                Field f = clazz.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException ignored) {
                // try the next possible name
            }
        }
        // If we get here none of the names matched – throw a clear exception
        throw new NoSuchFieldException(
                "None of the fields " + String.join(", ", possibleNames) + " exist in " + clazz);
    }
}
