package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addClassFactory_19_SBDTest {

    // Simple dummy class used as the key for the factory map
    private static class Dummy {}

    @Test
    public void testAddClassFactory() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // JsonReader.ClassFactory is not a functional interface, so we must use an anonymous class
        JsonReader.ClassFactory dummyFactory = new JsonReader.ClassFactory() {
            @Override
            public Object createObject(JsonReader reader, Map<String, Object> jsonObject) {
                // no‑op factory – simply return null
                return null;
            }
        };

        // Act
        builder.addClassFactory(Dummy.class, dummyFactory);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Then reach the private 'classFactoryMap' field inside the options object
        Field mapField = options.getClass().getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> classFactoryMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(options);

        // Assert
        assertNotNull("classFactoryMap should not be null", classFactoryMap);
        assertTrue("Map should contain the Dummy class as a key", classFactoryMap.containsKey(Dummy.class));
        assertSame("The stored factory should be the same instance that was added",
                dummyFactory, classFactoryMap.get(Dummy.class));
    }
}
