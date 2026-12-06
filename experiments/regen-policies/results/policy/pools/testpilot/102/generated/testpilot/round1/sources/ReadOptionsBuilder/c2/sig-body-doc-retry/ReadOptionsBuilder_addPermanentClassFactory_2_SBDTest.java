package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentClassFactory(Class, JsonReader.ClassFactory)}.
 */
public class ReadOptionsBuilder_addPermanentClassFactory_2_SBDTest {

    // Simple dummy class used as the key for the factory map.
    public static class DummyClass {
        // no‑op
    }

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // Obtain the private static map that holds the permanent factories.
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_CLASS_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> factoryMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(null);

        // Ensure a clean state before the test runs.
        factoryMap.remove(DummyClass.class);

        // Create a simple factory instance.  JsonReader.ClassFactory is not a functional
        // interface in the current library version, so we use an anonymous subclass.
        JsonReader.ClassFactory factory = new JsonReader.ClassFactory() {
            // No abstract methods to implement; the body can stay empty.
        };

        // Call the method under test.
        ReadOptionsBuilder.addPermanentClassFactory(DummyClass.class, factory);

        // Verify that the factory was stored in the map.
        assertTrue("Factory map should contain the DummyClass key", factoryMap.containsKey(DummyClass.class));
        assertSame("Stored factory should be the same instance that was added",
                factory, factoryMap.get(DummyClass.class));

        // Clean up – remove the entry so other tests are not affected.
        factoryMap.remove(DummyClass.class);
    }
}
