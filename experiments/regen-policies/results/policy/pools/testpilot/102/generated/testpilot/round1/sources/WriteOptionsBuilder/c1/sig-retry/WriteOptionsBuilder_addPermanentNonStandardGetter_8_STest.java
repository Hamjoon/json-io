package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_STest {

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Arrange – a dummy class to register a non‑standard getter for
        class Dummy {}

        // Act – add a permanent non‑standard getter
        WriteOptionsBuilder.addPermanentNonStandardGetter(Dummy.class, "myField", "myMethod");

        // Use reflection to obtain the internal map that stores the registrations.
        // The exact field name may vary between library versions, so we locate the first
        // static field whose type is a Map (raw type) and whose generic parameters are
        // compatible with Map<Class<?>, Map<String, String>>.
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    && Map.class.isAssignableFrom(f.getType())) {
                // Heuristic: the field should be a Map whose key type is Class.
                // Since generic types are erased at runtime we accept the first match.
                mapField = f;
                break;
            }
        }

        assertNotNull("Could not locate the internal PERMANENT_NON_STANDARD_GETTERS map via reflection",
                mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> internalMap =
                (Map<Class<?>, Map<String, String>>) mapField.get(null);

        try {
            // Assert – the outer map contains an entry for Dummy.class
            assertThat(internalMap, hasKey(Dummy.class));

            // Assert – the inner map contains the field‑to‑method mapping we added
            Map<String, String> fieldMap = internalMap.get(Dummy.class);
            assertThat(fieldMap, notNullValue());
            assertThat(fieldMap, hasEntry("myField", "myMethod"));
        } finally {
            // Clean‑up – remove the test entry so it does not affect other tests
            internalMap.remove(Dummy.class);
        }
    }
}
