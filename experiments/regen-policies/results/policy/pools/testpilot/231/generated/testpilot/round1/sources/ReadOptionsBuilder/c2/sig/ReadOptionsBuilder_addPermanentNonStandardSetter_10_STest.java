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
                (Map<Class<?>, Map<String, String>>) getPrivateField(options, "nonStandardSetters");

        assertNotNull("The non‑standard setters map should not be null", nonStandardSetters);
        Map<String, String> classMap = nonStandardSetters.get(targetClass);
        assertNotNull("A map for the target class should be present", classMap);
        assertEquals("The alias stored for the field is incorrect", alias, classMap.get(fieldName));
    }

    /**
     * Utility that extracts a private field value via reflection.
     *
     * @param target the object containing the field
     * @param name   the field name
     * @return the field value
     * @throws Exception if the field cannot be accessed
     */
    private static Object getPrivateField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }
}
