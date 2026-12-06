package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.LinkedList;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_46_SDTest {

    @Test
    public void testCoerceClass() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: register a coercion and capture the returned builder
        ReadOptionsBuilder returned = builder.coerceClass("java.util.ArrayList", LinkedList.class);

        // Assert: the method returns the same builder instance (fluent API)
        assertSame("coerceClass should return the same builder for chaining", builder, returned);

        // Build the ReadOptions instance that holds the internal configuration
        ReadOptions options = builder.build();

        // -----------------------------------------------------------------
        // Retrieve the map that stores class coercions.
        // The internal field name may change between library versions, so we
        // first try a public getter (if it exists) and fall back to reflection
        // on any Map‑typed field.
        // -----------------------------------------------------------------
        Map<String, Class<?>> coercions = null;

        // 1️⃣ Try a conventional getter
        try {
            Method getter = ReadOptions.class.getMethod("getClassCoercions");
            @SuppressWarnings("unchecked")
            Map<String, Class<?>> map = (Map<String, Class<?>>) getter.invoke(options);
            coercions = map;
        } catch (NoSuchMethodException ignored) {
            // ignore – continue to reflection fallback
        }

        // 2️⃣ Fallback: locate the first Map field (the library only has one)
        if (coercions == null) {
            Field targetField = null;
            for (Field f : ReadOptions.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    targetField = f;
                    break;
                }
            }
            assertNotNull("Unable to locate the class‑coercion map inside ReadOptions", targetField);
            targetField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Class<?>> map = (Map<String, Class<?>>) targetField.get(options);
            coercions = map;
        }

        // -----------------------------------------------------------------
        // Verify the map contains the expected entry
        // -----------------------------------------------------------------
        assertNotNull("Class coercion map should not be null", coercions);
        assertTrue("Class coercion map should contain the source class name",
                coercions.containsKey("java.util.ArrayList"));
        assertEquals("Destination class should be LinkedList.class",
                LinkedList.class, coercions.get("java.util.ArrayList"));
    }
}
