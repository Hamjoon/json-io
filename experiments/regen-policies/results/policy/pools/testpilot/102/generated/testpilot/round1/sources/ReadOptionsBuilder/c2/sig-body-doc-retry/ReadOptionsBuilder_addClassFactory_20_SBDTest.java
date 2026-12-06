package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addClassFactory_20_SBDTest {

    @Test
    public void testAddClassFactory() throws Exception {
        // Arrange: create a builder and a dummy factory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        class Dummy { }

        // JsonReader.ClassFactory is not a functional interface, so we must use an anonymous class
        JsonReader.ClassFactory dummyFactory = new JsonReader.ClassFactory() {
            @Override
            public Object newInstance(Class<?> type, Map<String, Object> json, ReadOptions options) {
                return new Dummy();
            }
        };

        // Act: add the factory for Dummy.class
        builder.addClassFactory(Dummy.class, dummyFactory);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The 'options' object should have a private field named 'classFactoryMap'
        Field mapField = options.getClass().getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> classFactoryMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(options);

        // Assert: the map contains the entry we added
        assertNotNull("classFactoryMap should not be null", classFactoryMap);
        assertTrue("classFactoryMap should contain Dummy.class as a key",
                classFactoryMap.containsKey(Dummy.class));
        assertSame("The stored factory should be the same instance that was added",
                dummyFactory, classFactoryMap.get(Dummy.class));
    }
}
