package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentClassFactory_2_SBDTest {

    // Simple dummy class used for the test
    public static class DummyClass {
        public String value;
    }

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // Obtain the private static map that holds the permanent factories
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_CLASS_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> factories =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(null);

        // Ensure the map does not already contain our test key
        factories.remove(DummyClass.class);

        // Create a simple factory that creates a DummyClass instance from a map
        JsonReader.ClassFactory factory = new JsonReader.ClassFactory() {
            @Override
            public Object createObject(Map<String, Object> jsonMap) {
                DummyClass d = new DummyClass();
                Object v = jsonMap.get("value");
                d.value = v == null ? null : v.toString();
                return d;
            }
        };

        // Call the method under test
        ReadOptionsBuilder.addPermanentClassFactory(DummyClass.class, factory);

        // Verify that the factory was stored in the internal map
        assertTrue("Factory map should contain the DummyClass key", factories.containsKey(DummyClass.class));
        assertSame("Stored factory should be the same instance that was added", factory, factories.get(DummyClass.class));

        // Clean up: remove the entry so other tests are not affected
        factories.remove(DummyClass.class);
    }
}
