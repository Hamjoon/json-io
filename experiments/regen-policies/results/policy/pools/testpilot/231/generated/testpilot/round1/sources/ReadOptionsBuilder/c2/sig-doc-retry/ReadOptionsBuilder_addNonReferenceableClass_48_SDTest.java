package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNonReferenceableClass_48_SDTest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add classes that should be treated as non‑referenceable
        builder.addNonReferenceableClass(String.class);
        builder.addNonReferenceableClass(Integer.class); // ensure more than one entry works

        // Build the immutable options object
        ReadOptions options = builder.build();

        // Use reflection to obtain the internal set of non‑referenceable classes
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonReferenceable = (Set<Class<?>>) getField(options, "nonReferenceableClasses");

        // Assert: the options contain the classes we added
        assertNotNull("ReadOptions must not be null", options);
        assertNotNull("Non‑referenceable class set must not be null", nonReferenceable);
        assertTrue("String.class should be registered as non‑referenceable",
                nonReferenceable.contains(String.class));
        assertTrue("Integer.class should be registered as non‑referenceable",
                nonReferenceable.contains(Integer.class));

        // The collection should contain exactly the two classes we added (no duplicates, no extras)
        assertEquals("Unexpected number of non‑referenceable classes",
                2, nonReferenceable.size());
    }

    /**
     * Helper that uses reflection to read a private field value.
     *
     * @param target the object containing the field
     * @param name   the field name
     * @return the field value
     * @throws Exception if the field cannot be accessed
     */
    private static Object getField(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }
}
