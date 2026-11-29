package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentClassFactory_2_SBTest {

    // Simple dummy class used as a key in the factory map
    private static class Dummy {}

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // Arrange
        Class<?> testClass = Dummy.class;
        JsonReader.ClassFactory factory = Mockito.mock(JsonReader.ClassFactory.class);

        // Obtain the private static map that stores permanent factories
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_CLASS_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> factoryMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(null);

        // Preserve any existing entry for the test class and ensure a clean state
        JsonReader.ClassFactory original = factoryMap.remove(testClass);

        try {
            // Act
            ReadOptionsBuilder.addPermanentClassFactory(testClass, factory);

            // Assert
            assertTrue("Factory map should contain the test class after addition",
                    factoryMap.containsKey(testClass));
            assertSame("The stored factory must be the exact instance supplied",
                    factory, factoryMap.get(testClass));
        } finally {
            // Cleanup: restore original state to avoid side‑effects on other tests
            if (original != null) {
                factoryMap.put(testClass, original);
            } else {
                factoryMap.remove(testClass);
            }
        }
    }
}
