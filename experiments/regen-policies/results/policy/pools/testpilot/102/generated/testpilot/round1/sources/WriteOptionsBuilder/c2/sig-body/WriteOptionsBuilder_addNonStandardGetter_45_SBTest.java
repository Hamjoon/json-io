package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonStandardGetter_45_SBTest {

    // Simple dummy class used for testing
    private static class Dummy {}

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act
        builder.addNonStandardGetter(Dummy.class, "myField", "myGetter");

        // Use reflection to reach the private 'options' field inside the builder
        Object options = getPrivateField(builder, "options");
        // Inside the options object, the map that stores non‑standard getters is called 'nonStandardGetters'
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> nonStandardGetters =
                (Map<Class<?>, Map<String, String>>) getPrivateField(options, "nonStandardGetters");

        // Assert that the outer map contains an entry for Dummy.class
        assertTrue("nonStandardGetters should contain the Dummy class key", nonStandardGetters.containsKey(Dummy.class));

        // Retrieve the inner map for Dummy.class
        Map<String, String> innerMap = nonStandardGetters.get(Dummy.class);

        // Verify that the inner map contains the expected field‑to‑method mapping
        assertEquals("Inner map should contain exactly one entry", 1, innerMap.size());
        assertTrue("Inner map should contain the field name 'myField'", innerMap.containsKey("myField"));
        assertEquals("Getter method name should be 'myGetter'", "myGetter", innerMap.get("myField"));

        // Adding a second non‑standard getter for the same class should not replace the first entry
        builder.addNonStandardGetter(Dummy.class, "otherField", "otherGetter");
        assertEquals("Inner map should now contain two entries", 2, innerMap.size());
        assertEquals("Second getter should be stored correctly", "otherGetter", innerMap.get("otherField"));
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target the object from which to read the field
     * @param name   the name of the field
     * @return the field's value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String name) throws Exception {
        Field field = null;
        Class<?> cls = target.getClass();
        // Walk the class hierarchy to find the field (in case it's declared in a superclass)
        while (cls != null) {
            try {
                field = cls.getDeclaredField(name);
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        if (field == null) {
            throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + target.getClass());
        }
        field.setAccessible(true);
        return field.get(target);
    }
}
