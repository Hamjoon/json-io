package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addClassFactory_20_SBDTest {

    // A simple dummy class used only for the purpose of the test.
    private static class DummyClass { }

    @Test
    public void testAddClassFactory() throws Exception {
        // Arrange – create a builder and a dummy factory.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // JsonReader.ClassFactory is not a functional interface in this version of the library,
        // so we create an anonymous implementation instead of using a lambda.
        JsonReader.ClassFactory dummyFactory = new JsonReader.ClassFactory() {
            @Override
            public Object newInstance(JsonReader reader, Class<?> clazz) {
                // no‑op factory – simply return null
                return null;
            }
        };

        // Act – add the factory and capture the returned builder for fluent‑API verification.
        ReadOptionsBuilder returned = builder.addClassFactory(DummyClass.class, dummyFactory);

        // Assert – the builder returns itself (fluent API).
        assertSame("addClassFactory should return the same builder instance", builder, returned);

        // Use reflection to inspect the internal map that stores class‑factory associations.
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field mapField = options.getClass().getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> classFactoryMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(options);

        // Verify that the map contains the expected entry.
        assertTrue("classFactoryMap should contain the DummyClass key",
                classFactoryMap.containsKey(DummyClass.class));
        assertSame("The stored factory must be the same instance that was added",
                dummyFactory, classFactoryMap.get(DummyClass.class));
    }
}
