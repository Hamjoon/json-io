package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#addClassFactory(Class, JsonReader.ClassFactory)}.
 */
public class ReadOptionsBuilder_addClassFactory_20_STest {

    // a simple dummy class used as a key for the factory map
    private static class Dummy {}

    @Test
    public void testAddClassFactory() throws Exception {
        // arrange – create a builder and a mock factory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        @SuppressWarnings("unchecked")
        JsonReader.ClassFactory<Dummy> mockFactory = (JsonReader.ClassFactory<Dummy>) Mockito.mock(JsonReader.ClassFactory.class);

        // act – add the factory for Dummy.class
        builder.addClassFactory(Dummy.class, mockFactory);

        // assert – the internal map of the builder now contains the entry
        // The field name used by ReadOptionsBuilder is "classFactories" (checked via reflection)
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("classFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory<?>> factories = (Map<Class<?>, JsonReader.ClassFactory<?>>) mapField.get(builder);

        assertNotNull("The classFactories map should have been created", factories);
        assertTrue("The map should contain the Dummy class as a key", factories.containsKey(Dummy.class));
        assertSame("The stored factory must be the same instance that was added",
                mockFactory, factories.get(Dummy.class));
    }
}
