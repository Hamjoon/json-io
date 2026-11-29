package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentClassFactory_2_STest {

    // A simple dummy class used as the key for the factory map
    private static class Dummy {}

    // A dummy factory that simply returns null (the behavior is irrelevant for this test)
    private static class DummyFactory implements JsonReader.ClassFactory {
        // The signature of the method must match the one defined in JsonReader.ClassFactory.
        // In json‑io the method is: Object newInstance(JsonReader reader, Object json, Class<?> type)
        @Override
        public Object newInstance(JsonReader reader, Object json, Class<?> type) {
            return null;
        }
    }

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // Obtain the private static PERMANENT_CLASS_FACTORIES map from JsonReader
        Field mapField = JsonReader.class.getDeclaredField("PERMANENT_CLASS_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> factoryMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(null);

        // Ensure a clean state for the test key
        factoryMap.remove(Dummy.class);

        // Verify the map does not contain the Dummy class before adding
        assertFalse("Factory map should not contain Dummy before addition", factoryMap.containsKey(Dummy.class));

        // Create a dummy factory and add it via the builder method under test
        DummyFactory dummyFactory = new DummyFactory();
        ReadOptionsBuilder.addPermanentClassFactory(Dummy.class, dummyFactory);

        // Verify that the map now contains the entry and that the stored factory is the same instance
        assertTrue("Factory map should contain Dummy after addition", factoryMap.containsKey(Dummy.class));
        assertSame("Stored factory should be the same instance that was added", dummyFactory, factoryMap.get(Dummy.class));

        // Clean up: remove the entry to avoid side‑effects for other tests
        factoryMap.remove(Dummy.class);
        assertFalse("Factory map should be clean after removal", factoryMap.containsKey(Dummy.class));
    }
}
