package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addClassFactory_20_SBTest {

    // a simple dummy class used as the key in the factory map
    private static class Dummy {}

    @Test
    public void testAddClassFactory() throws Exception {
        // arrange – create a mock ClassFactory for the Dummy class
        @SuppressWarnings("unchecked")
        JsonReader.ClassFactory<Dummy> mockFactory = (JsonReader.ClassFactory<Dummy>) Mockito.mock(JsonReader.ClassFactory.class);

        // act – add the factory to the builder and build the ReadOptions instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addClassFactory(Dummy.class, mockFactory);
        ReadOptions options = builder.build();

        // assert – the internal classFactoryMap contains the expected entry
        Field mapField = ReadOptions.class.getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory<?>> map = (Map<Class<?>, JsonReader.ClassFactory<?>>) mapField.get(options);

        assertNotNull("classFactoryMap should not be null", map);
        assertTrue("classFactoryMap should contain the Dummy key", map.containsKey(Dummy.class));
        assertSame("The stored factory should be the mock we added", mockFactory, map.get(Dummy.class));
    }
}
