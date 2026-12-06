package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addClassFactory_20_STest {

    @Test
    public void testAddClassFactory() throws Exception {
        // Arrange – create a builder and a dummy factory for a known class
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        JsonReader.ClassFactory dummyFactory = new JsonReader.ClassFactory() {
            @Override
            public Object newInstance(JsonReader reader, Class<?> type) {
                // simple dummy instance – could be anything
                return "dummy";
            }
        };

        // Act – register the factory and build the options
        builder.addClassFactory(String.class, dummyFactory);
        ReadOptions options = builder.build();

        // Assert – the built ReadOptions must contain the factory for String.class
        // The internal map is private; use reflection to obtain it.
        Field mapField = ReadOptions.class.getDeclaredField("classFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> factories =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(options);

        assertNotNull("Factory map should not be null", factories);
        assertTrue("Factory map should contain entry for String.class", factories.containsKey(String.class));
        assertSame("Factory instance should be the one we registered",
                dummyFactory, factories.get(String.class));
    }
}
