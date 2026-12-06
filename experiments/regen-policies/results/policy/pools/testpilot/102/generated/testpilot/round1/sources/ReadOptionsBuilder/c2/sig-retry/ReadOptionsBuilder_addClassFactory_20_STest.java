package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addClassFactory_20_STest {

    // Simple dummy class used as the key for the factory map
    private static class DummyClass {}

    @Test
    public void testAddClassFactory() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // JsonReader.ClassFactory is a raw (non‑generic) type, so we must use the raw form.
        @SuppressWarnings("unchecked")
        JsonReader.ClassFactory mockFactory = (JsonReader.ClassFactory) Mockito.mock(JsonReader.ClassFactory.class);

        // Act
        ReadOptionsBuilder returned = builder.addClassFactory(DummyClass.class, mockFactory);

        // Assert that the builder returns itself (fluent API)
        assertSame("addClassFactory should return the same builder instance", builder, returned);

        // Use reflection to inspect the private map that stores class factories
        Field factoriesField = ReadOptionsBuilder.class.getDeclaredField("classFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> factoriesMap =
                (Map<Class<?>, JsonReader.ClassFactory>) factoriesField.get(builder);

        // Verify that the map contains the entry we added
        assertNotNull("The internal classFactories map should not be null", factoriesMap);
        assertTrue("The map should contain the DummyClass key", factoriesMap.containsKey(DummyClass.class));
        assertSame("The factory stored in the map should be the one we supplied",
                mockFactory, factoriesMap.get(DummyClass.class));
    }
}
