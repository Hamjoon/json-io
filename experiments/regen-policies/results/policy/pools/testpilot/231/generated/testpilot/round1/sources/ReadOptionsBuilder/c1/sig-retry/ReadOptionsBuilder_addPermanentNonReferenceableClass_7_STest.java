package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentNonReferenceableClass(Class)}.
 */
public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_STest {

    /** Simple class used as a marker for the test. */
    public static class Dummy {}

    @Test
    public void testAddPermanentNonReferenceableClass() throws Exception {
        // Arrange – create a builder and a dummy class reference
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> dummyClass = Dummy.class;

        // Act – add the dummy class as a permanent non‑referenceable class and build the options
        builder.addPermanentNonReferenceableClass(dummyClass);
        ReadOptions options = builder.build();

        // Assert – the built ReadOptions must contain the dummy class in its permanent set.
        // Prefer a public accessor if it exists; otherwise fall back to reflection.
        Set<Class<?>> permanentSet = obtainPermanentSet(options);

        assertNotNull("The permanent non‑referenceable set should not be null", permanentSet);
        assertTrue("The set should contain the class added via the builder",
                permanentSet.contains(dummyClass));
    }

    /**
     * Retrieves the permanent non‑referenceable class set from a {@link ReadOptions}
     * instance. Tries a public getter first; if none is present, falls back to
     * reflection using the known possible field names.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> obtainPermanentSet(ReadOptions options) throws Exception {
        // 1. Try a public getter (the library may expose one)
        try {
            Method getter = ReadOptions.class.getMethod("getPermanentNonReferenceableClasses");
            Object result = getter.invoke(options);
            if (result instanceof Set) {
                return (Set<Class<?>>) result;
            }
        } catch (NoSuchMethodException ignored) {
            // No public getter – continue to reflection path
        }

        // 2. Try known field names via reflection
        String[] possibleFieldNames = {
                "permanentNonReferenceableClasses",
                "permanentNonReferenceableClassSet",
                "permanentNonReferenceableClass"
        };

        for (String fieldName : possibleFieldNames) {
            try {
                Field field = ReadOptions.class.getDeclaredField(fieldName);
                field.setAccessible(true);
                Object value = field.get(options);
                if (value instanceof Set) {
                    return (Set<Class<?>>) value;
                }
            } catch (NoSuchFieldException ignored) {
                // try next possible name
            }
        }

        // If we get here, the internal representation has changed and the test cannot proceed.
        throw new IllegalStateException("Unable to locate the permanent non‑referenceable class set in ReadOptions.");
    }
}
