package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentClassFactory_2_SBDTest {

    // A simple dummy class to use as the key for the factory map
    private static class DummyClass {}

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // Create a mock factory (the actual behavior is irrelevant for this test)
        JsonReader.ClassFactory mockFactory = Mockito.mock(JsonReader.ClassFactory.class);

        // Ensure the map does not already contain our entry (clean state)
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_CLASS_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> factoryMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(null);
        factoryMap.remove(DummyClass.class); // just in case a previous test left it

        // Call the method under test
        ReadOptionsBuilder.addPermanentClassFactory(DummyClass.class, mockFactory);

        // Verify that the map now contains the expected entry
        assertTrue("Factory map should contain the DummyClass key", factoryMap.containsKey(DummyClass.class));
        assertSame("Factory map should contain the exact factory instance we added",
                mockFactory, factoryMap.get(DummyClass.class));

        // Clean up: remove the entry so other tests are not affected
        factoryMap.remove(DummyClass.class);
    }
}
