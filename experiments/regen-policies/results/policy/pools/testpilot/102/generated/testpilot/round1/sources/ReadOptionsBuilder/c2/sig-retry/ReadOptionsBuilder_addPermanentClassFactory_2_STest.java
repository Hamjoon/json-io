package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentClassFactory(Class, JsonReader.ClassFactory)}.
 *
 * The original test accessed a non‑existent field called {@code classFactories} on {@link JsonReader}.
 * The actual field name is an implementation detail and may change between library versions.
 * To make the test robust we locate the first {@code Map<Class<?>, JsonReader.ClassFactory>}
 * field in {@code JsonReader} via reflection, rather than relying on a hard‑coded name.
 */
public class ReadOptionsBuilder_addPermanentClassFactory_2_STest {

    /** Simple dummy class used only for the test. */
    private static class Dummy {}

    @Test
    @SuppressWarnings("unchecked")
    public void testAddPermanentClassFactory() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a mock factory and locate the static map that holds
        // the permanent factories inside JsonReader.
        // -----------------------------------------------------------------
        JsonReader.ClassFactory mockFactory = Mockito.mock(JsonReader.ClassFactory.class);

        // Find the static Map<Class<?>, JsonReader.ClassFactory> field in JsonReader.
        Field factoriesField = null;
        for (Field f : JsonReader.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object value = f.get(null);
                if (value instanceof Map) {
                    // Heuristic: the map should contain Class keys and ClassFactory values.
                    // We accept the first matching field.
                    factoriesField = f;
                    break;
                }
            }
        }
        assertNotNull("Could not locate the permanent class‑factory map in JsonReader", factoriesField);

        Map<Class<?>, JsonReader.ClassFactory> classFactories =
                (Map<Class<?>, JsonReader.ClassFactory>) factoriesField.get(null);

        // Preserve any existing entry for Dummy so we can restore it later.
        JsonReader.ClassFactory original = classFactories.remove(Dummy.class);

        try {
            // -----------------------------------------------------------------
            // Act – register the mock factory as a permanent factory for Dummy.
            // -----------------------------------------------------------------
            ReadOptionsBuilder.addPermanentClassFactory(Dummy.class, mockFactory);

            // -----------------------------------------------------------------
            // Assert – the map now contains the entry and the stored factory is
            // exactly the mock we supplied.
            // -----------------------------------------------------------------
            assertTrue("Permanent factory map should contain Dummy class",
                    classFactories.containsKey(Dummy.class));
            assertSame("Stored factory must be the mock we added",
                    mockFactory, classFactories.get(Dummy.class));
        } finally {
            // -----------------------------------------------------------------
            // Cleanup – restore the original state of the static map.
            // -----------------------------------------------------------------
            if (original != null) {
                classFactories.put(Dummy.class, original);
            } else {
                classFactories.remove(Dummy.class);
            }
        }
    }
}
