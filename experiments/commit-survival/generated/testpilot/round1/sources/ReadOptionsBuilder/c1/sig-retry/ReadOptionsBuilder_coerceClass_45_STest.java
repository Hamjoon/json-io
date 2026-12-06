package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasEntry;

public class ReadOptionsBuilder_coerceClass_45_STest {

    @Test
    public void testCoerceClass() throws Exception {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – register a coercion and capture the returned builder
        ReadOptionsBuilder returned = builder.coerceClass("java.util.ArrayList", java.util.LinkedList.class);

        // Assert – the method should be fluent (return the same instance)
        assertSame("coerceClass should return the same builder instance", builder, returned);

        // -----------------------------------------------------------------
        // The internal map that stores the class‑coercion entries is private.
        // Its exact name has changed across library versions (e.g. "coerceClasses"
        // or "coerceClassMap").  To keep the test robust we try both names and,
        // if neither is present, fall back to the first Map‑typed field we can
        // find via reflection.
        // -----------------------------------------------------------------
        Field mapField;
        try {
            mapField = ReadOptionsBuilder.class.getDeclaredField("coerceClasses");
        } catch (NoSuchFieldException e1) {
            try {
                mapField = ReadOptionsBuilder.class.getDeclaredField("coerceClassMap");
            } catch (NoSuchFieldException e2) {
                // As a last resort, locate any Map field in the class.
                mapField = null;
                for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
                    if (Map.class.isAssignableFrom(f.getType())) {
                        mapField = f;
                        break;
                    }
                }
                if (mapField == null) {
                    fail("Unable to locate the internal coercion map in ReadOptionsBuilder");
                }
            }
        }

        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> coerceMap = (Map<String, Class<?>>) mapField.get(builder);

        // Verify the map is not null and contains the expected entry
        assertNotNull("The internal coercion map must not be null", coerceMap);
        assertThat("The coercion map should contain the registered entry",
                coerceMap, hasEntry("java.util.ArrayList", java.util.LinkedList.class));
    }
}
