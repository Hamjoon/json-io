package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addIncludedFields_40_SDTest {

    // Simple POJO used for the test
    public static class Sample {
        public String field1;
        public int field2;
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> targetClass = Sample.class;
        Collection<String> included = Collections.singletonList("field1");

        // Act
        builder.addIncludedFields(targetClass, included);

        // -----------------------------------------------------------------
        // Locate the internal map that stores the "included fields" configuration.
        // The exact field name is not part of the public API, but the source
        // code uses a field whose name contains the word "included".  We look
        // for a Map‑typed field whose name matches that pattern.
        // -----------------------------------------------------------------
        Field mapField = null;
        for (Field f : builder.getClass().getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())
                && f.getName().toLowerCase().contains("included")) {
                mapField = f;
                break;
            }
        }

        // If the implementation changes and the field name no longer contains
        // "included", fall back to the first Map‑typed field (the original
        // behaviour of the failing test).  This keeps the test robust while
        // still failing loudly if no such field exists.
        if (mapField == null) {
            for (Field f : builder.getClass().getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    mapField = f;
                    break;
                }
            }
        }

        assertNotNull("Could not locate the internal Map that holds included fields", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> includedMap =
                (Map<Class<?>, Collection<String>>) mapField.get(builder);

        // Assert
        assertTrue("The map should contain an entry for the target class", includedMap.containsKey(targetClass));
        Collection<String> stored = includedMap.get(targetClass);
        assertNotNull("Stored collection for the class should not be null", stored);
        assertThat("Stored collection should contain exactly the supplied field name",
                stored, containsInAnyOrder("field1"));
    }
}
