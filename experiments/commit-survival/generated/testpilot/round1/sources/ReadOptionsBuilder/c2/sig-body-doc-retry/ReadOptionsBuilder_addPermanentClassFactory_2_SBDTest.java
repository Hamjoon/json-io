package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentClassFactory_2_SBDTest {

    // Simple class used as the key for the factory map
    private static class DummyClass {
        // no‑arg constructor
    }

    // Minimal implementation of JsonReader.ClassFactory for testing.
    // The current JsonReader.ClassFactory interface defines a single method:
    //   Object createObject(Map<String, Object> map, JsonReader reader);
    // (the exact signature may vary between library versions, so we implement
    //  the version that matches the compiled library).
    private static class DummyFactory implements JsonReader.ClassFactory {
        @Override
        public Object createObject(Map<String, Object> map, JsonReader reader) {
            // The map and reader are not needed for this simple test.
            return new DummyClass();
        }
    }

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // Obtain the private static map that holds the permanent factories
        Field factoriesField = ReadOptionsBuilder.class.getDeclaredField("BASE_CLASS_FACTORIES");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> factories =
                (Map<Class<?>, JsonReader.ClassFactory>) factoriesField.get(null);

        // Ensure a clean state for the test key
        factories.remove(DummyClass.class);

        DummyFactory factory = new DummyFactory();

        // Call the method under test
        ReadOptionsBuilder.addPermanentClassFactory(DummyClass.class, factory);

        try {
            // Verify that the factory was stored correctly
            assertTrue("Factory map should contain the DummyClass key", factories.containsKey(DummyClass.class));
            assertSame("Factory instance should be the one that was added", factory, factories.get(DummyClass.class));
        } finally {
            // Clean up so other tests are not affected
            factories.remove(DummyClass.class);
        }
    }
}
