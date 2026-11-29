package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceClassFactories_18_SDTest {

    @Test
    public void testReplaceClassFactories() throws Exception {
        // Arrange – create a map with a dummy ClassFactory
        Map<Class<?>, JsonReader.ClassFactory> factories = new HashMap<>();
        JsonReader.ClassFactory dummyFactory = new JsonReader.ClassFactory() {
            @Override
            public Object newInstance(Class<?> cls) {
                return null;
            }

            @Override
            public void setValue(Object instance, String fieldName, Object value) {
                // no‑op
            }
        };
        factories.put(String.class, dummyFactory);

        // Act – create a builder and replace its class‑factory map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.replaceClassFactories(factories);

        // Assert – the method returns the same builder (fluent API)
        assertSame("replaceClassFactories should return the same builder instance", builder, returned);

        // Use reflection to obtain the private field that stores the factories
        Field factoriesField = ReadOptionsBuilder.class.getDeclaredField("classFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> actual = (Map<Class<?>, JsonReader.ClassFactory>) factoriesField.get(builder);

        // Verify that the internal map is exactly the one we supplied
        assertSame("The internal classFactories map should be the same instance supplied", factories, actual);
        // And that it contains the expected entry
        assertEquals("The map should contain the entry we added", dummyFactory, actual.get(String.class));
    }
}
