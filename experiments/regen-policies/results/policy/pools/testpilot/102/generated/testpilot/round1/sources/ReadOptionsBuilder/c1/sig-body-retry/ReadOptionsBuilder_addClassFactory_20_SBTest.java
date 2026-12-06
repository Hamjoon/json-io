package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.CoreMatchers.sameInstance;

/**
 * Tests for {@link ReadOptionsBuilder#addClassFactory(Class, JsonReader.ClassFactory)}.
 */
public class ReadOptionsBuilder_addClassFactory_20_SBTest {

    // Simple dummy class used as a key in the factory map
    private static class Dummy {}

    @Test
    public void testAddClassFactory() throws Exception {
        // Arrange – create a builder and a mock factory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        JsonReader.ClassFactory factory = Mockito.mock(JsonReader.ClassFactory.class);

        // Act – add the factory for Dummy.class and build the options
        builder.addClassFactory(Dummy.class, factory);
        // The builder creates a ReadOptions instance internally; obtain it via reflection
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object readOptions = optionsField.get(builder);

        // The ReadOptions class holds the map named "classFactoryMap"
        Field mapField = readOptions.getClass().getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> classFactoryMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(readOptions);

        // Assert – the map contains the entry we added
        assertNotNull("classFactoryMap should not be null", classFactoryMap);
        assertTrue("classFactoryMap should contain Dummy.class as a key",
                classFactoryMap.containsKey(Dummy.class));
        assertThat("Factory instance should be the one we supplied",
                classFactoryMap.get(Dummy.class), sameInstance(factory));
    }
}
