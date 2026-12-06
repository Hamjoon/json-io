package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentWriter(Class, JsonWriter.JsonClassWriter)}.
 */
public class WriteOptionsBuilder_addPermanentWriter_7_SDTest {

    /** Simple class used for the test. */
    public static class Dummy {}

    @Test
    public void testAddPermanentWriter() throws Exception {
        // --- arrange ---------------------------------------------------------
        // a writer that simply records that it was called (no real JSON work needed)
        JsonWriter.JsonClassWriter writer = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter jsonWriter, java.io.OutputStream out) {
                // no‑op for this test
            }
        };

        // --- act -------------------------------------------------------------
        WriteOptionsBuilder.addPermanentWriter(Dummy.class, writer);

        // --- assert ----------------------------------------------------------
        // Find the static map that holds the permanent writers.
        Map<Class<?>, JsonWriter.JsonClassWriter> permanentMap = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<Class<?>, JsonWriter.JsonClassWriter> candidate =
                        (Map<Class<?>, JsonWriter.JsonClassWriter>) f.get(null);
                // Heuristic: the map must contain our entry after the call.
                if (candidate != null && candidate.containsKey(Dummy.class)) {
                    permanentMap = candidate;
                    break;
                }
            }
        }

        assertNotNull("Could not locate the permanent writers map in WriteOptionsBuilder", permanentMap);
        assertSame("The writer stored in the permanent map is not the one we added",
                writer, permanentMap.get(Dummy.class));

        // --- cleanup ---------------------------------------------------------
        // Remove the test entry so it does not affect other tests.
        permanentMap.remove(Dummy.class);
    }
}
