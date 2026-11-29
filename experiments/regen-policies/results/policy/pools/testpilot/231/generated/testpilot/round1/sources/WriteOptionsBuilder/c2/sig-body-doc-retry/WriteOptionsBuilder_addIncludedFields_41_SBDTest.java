package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Collection;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addIncludedFields_41_SBDTest {

    @Test
    public void testAddIncludedFields() throws Exception {
        // ----- arrange -------------------------------------------------------
        class A { public int x; public String y; }
        class B { public double z; }

        Map<Class<?>, Collection<String>> input = new HashMap<>();
        input.put(A.class, Arrays.asList("x", "y"));
        input.put(B.class, Collections.singleton("z"));

        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // ----- act -----------------------------------------------------------
        builder.addIncludedFields(input);

        // ----- reflect to obtain the internal map ---------------------------
        Field internalMapField = locateIncludedFieldsMap();

        internalMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internal =
                (Map<Class<?>, Collection<String>>) internalMapField.get(builder);

        // ----- assert ---------------------------------------------------------
        assertNotNull("Internal map should not be null", internal);
        assertEquals("Internal map should contain two entries", 2, internal.size());

        assertThat("Fields for class A should be present",
                internal.get(A.class), containsInAnyOrder("x", "y"));
        assertThat("Fields for class B should be present",
                internal.get(B.class), contains("z"));
    }

    /**
     * Locate the field inside {@link WriteOptionsBuilder} that stores the
     * map of included field names.  The exact field name has changed across
     * library versions, so we search for a {@code Map<Class<?>, Collection<String>>}
     * whose name contains the word "included".  If none is found we fall back
     * to the first {@code Map} field we encounter.
     *
     * @return the {@link Field} representing the internal map
     * @throws NoSuchFieldException if no suitable field can be located
     */
    private static Field locateIncludedFieldsMap() throws NoSuchFieldException {
        // First try the historically used names
        String[] possibleNames = {"includedFieldNames", "includedFields", "includedFieldMap", "includedFieldsMap"};
        for (String name : possibleNames) {
            try {
                Field f = WriteOptionsBuilder.class.getDeclaredField(name);
                if (Map.class.isAssignableFrom(f.getType())) {
                    return f;
                }
            } catch (NoSuchFieldException ignored) {
                // continue searching
            }
        }

        // If none of the known names exist, search all declared fields for a matching type
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // Heuristic: field name should contain "included"
                if (f.getName().toLowerCase().contains("included")) {
                    return f;
                }
            }
        }

        // As a last resort, return the first Map field we find
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                return f;
            }
        }

        throw new NoSuchFieldException("Unable to locate the internal included‑fields map in WriteOptionsBuilder");
    }
}
