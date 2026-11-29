package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addClassFactory_20_SBDTest {

    // Simple dummy class used for the test
    public static class Dummy {
        // no‑arg constructor
    }

    @Test
    public void testAddClassFactory() throws Exception {
        // Arrange – create a builder and a mock factory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // JsonReader.ClassFactory is not generic, so we use the raw type
        @SuppressWarnings("unchecked")
        JsonReader.ClassFactory factory = (JsonReader.ClassFactory) Mockito.mock(JsonReader.ClassFactory.class);

        // Act – add the factory for Dummy.class
        ReadOptionsBuilder returned = builder.addClassFactory(Dummy.class, factory);

        // Assert – the builder returns itself for chaining
        assertSame("addClassFactory should return the same builder instance", builder, returned);

        // Use reflection to inspect the internal map that stores class‑factory associations
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field mapField = options.getClass().getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> classFactoryMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(options);

        // Verify that the map contains the expected entry
        assertTrue("classFactoryMap should contain the Dummy class key", classFactoryMap.containsKey(Dummy.class));
        assertSame("The stored factory should be the same instance that was added", factory, classFactoryMap.get(Dummy.class));
    }
}
