package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#addClassFactory(Class, JsonReader.ClassFactory)}.
 */
public class ReadOptionsBuilder_addClassFactory_19_SBDTest {

    /** Simple dummy class used as a key for the factory map. */
    public static class Dummy {}

    @Test
    public void testAddClassFactory() throws Exception {
        // Arrange: create a builder and a mock factory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        JsonReader.ClassFactory mockFactory = new JsonReader.ClassFactory() {
            @Override
            public Object newInstance(Class<?> clazz) {
                return null;
            }
        };

        // Act: add the factory and capture the returned builder
        ReadOptionsBuilder returned = builder.addClassFactory(Dummy.class, mockFactory);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addClassFactory should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, locate the 'classFactoryMap' field
        Field mapField = options.getClass().getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> classFactoryMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(options);

        // Verify that the map contains the expected entry
        assertTrue("classFactoryMap should contain the Dummy class as a key",
                classFactoryMap.containsKey(Dummy.class));
        assertSame("The factory associated with Dummy should be the mockFactory",
                mockFactory, classFactoryMap.get(Dummy.class));
    }
}
