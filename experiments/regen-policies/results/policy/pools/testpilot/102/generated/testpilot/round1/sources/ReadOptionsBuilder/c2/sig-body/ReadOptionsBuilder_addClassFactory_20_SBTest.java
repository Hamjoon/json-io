package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addClassFactory_20_SBTest {

    // Simple dummy class used as a key in the factory map
    private static class Dummy {}

    @Test
    public void testAddClassFactory() throws Exception {
        // Arrange: create builder and a mock factory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        JsonReader.ClassFactory factory = Mockito.mock(JsonReader.ClassFactory.class);

        // Act: add the factory for Dummy.class
        builder.addClassFactory(Dummy.class, factory);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the private 'classFactoryMap' field
        Field mapField = options.getClass().getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> classFactoryMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(options);

        // Assert: the map contains the entry we added
        assertTrue("classFactoryMap should contain Dummy.class as a key", classFactoryMap.containsKey(Dummy.class));
        assertSame("The stored factory should be the same instance that was added", factory, classFactoryMap.get(Dummy.class));
    }
}
