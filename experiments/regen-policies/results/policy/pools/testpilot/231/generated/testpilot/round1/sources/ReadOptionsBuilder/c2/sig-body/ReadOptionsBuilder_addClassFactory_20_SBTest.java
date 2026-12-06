package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addClassFactory_20_SBTest {

    @Test
    public void testAddClassFactory() {
        // Arrange – create a builder and a mock factory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> targetClass = String.class;                     // any class is fine
        JsonReader.ClassFactory factory = Mockito.mock(JsonReader.ClassFactory.class);

        // Act – add the factory and capture the returned builder
        ReadOptionsBuilder returned = builder.addClassFactory(targetClass, factory);

        // Assert – the builder should be returned (fluent API)
        assertSame("addClassFactory should return the same builder instance", builder, returned);

        // Use reflection to inspect the internal map that stores the factories
        try {
            // ReadOptionsBuilder has a private field named "options"
            Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);

            // The options object has a private field named "classFactoryMap"
            Field mapField = options.getClass().getDeclaredField("classFactoryMap");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, JsonReader.ClassFactory> classFactoryMap =
                    (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(options);

            // Verify that the map contains the expected entry
            assertTrue("classFactoryMap should contain the target class",
                    classFactoryMap.containsKey(targetClass));
            assertSame("The stored factory must be the one that was added",
                    factory, classFactoryMap.get(targetClass));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while inspecting ReadOptionsBuilder internals: " + e);
        }
    }
}
