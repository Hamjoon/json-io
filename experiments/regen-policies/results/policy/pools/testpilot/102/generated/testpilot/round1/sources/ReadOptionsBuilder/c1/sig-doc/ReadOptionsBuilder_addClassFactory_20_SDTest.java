package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addClassFactory_20_SDTest {

    // a simple dummy class to associate a factory with
    private static class Dummy {}

    @Test
    public void testAddClassFactory() throws Exception {
        // arrange – create the builder and a mock factory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        @SuppressWarnings("unchecked")
        JsonReader.ClassFactory<Dummy> mockFactory = (JsonReader.ClassFactory<Dummy>) org.mockito.Mockito.mock(JsonReader.ClassFactory.class);

        // act – add the factory and capture the returned builder
        ReadOptionsBuilder returned = builder.addClassFactory(Dummy.class, mockFactory);

        // assert – the method returns the same builder (fluent API)
        assertSame("addClassFactory should return the same builder instance", builder, returned);

        // use reflection to inspect the internal map that stores class‑factory associations
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("classFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory<?>> factories = (Map<Class<?>, JsonReader.ClassFactory<?>>) mapField.get(builder);

        // the map must contain the entry we just added
        assertTrue("Factory map should contain the Dummy class", factories.containsKey(Dummy.class));
        assertEquals("Factory stored for Dummy class should be the mock we supplied",
                mockFactory, factories.get(Dummy.class));
    }
}
