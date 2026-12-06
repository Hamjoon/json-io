package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentClassFactory_2_SBTest {

    // a simple dummy class to use as a key
    private static class Dummy {}

    // a dummy factory implementation
    private static class DummyFactory implements JsonReader.ClassFactory {
        @Override
        public Object create(Class<?> clazz) {
            return new Dummy(); // never actually used in this test
        }
    }

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // Arrange
        DummyFactory factory = new DummyFactory();

        // Act – add the factory to the permanent map
        ReadOptionsBuilder.addPermanentClassFactory(Dummy.class, factory);

        // Use reflection to obtain the private static map that stores the factories
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_CLASS_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> map =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(null);

        try {
            // Assert – the map contains the entry we just added
            assertTrue("BASE_CLASS_FACTORIES should contain the Dummy key", map.containsKey(Dummy.class));
            assertSame("The stored factory must be the same instance that was added",
                    factory, map.get(Dummy.class));
        } finally {
            // Clean‑up: remove the entry so other tests are not affected
            map.remove(Dummy.class);
        }
    }
}
