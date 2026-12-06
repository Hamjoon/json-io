package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.JsonReader.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceClassFactories_19_STest {

    @Test
    public void testReplaceClassFactories() throws Exception {
        // Arrange: create a custom factory for Throwable that returns a specific RuntimeException
        ClassFactory customFactory = new ClassFactory() {
            @Override
            public Object newInstance(Class<?> type, JsonObject jsonObject, Resolver resolver) {
                // The parameters are ignored for this test – we just return a RuntimeException
                return new RuntimeException("created by custom factory");
            }
        };

        Map<Class<?>, ClassFactory> factories = new HashMap<>();
        factories.put(Throwable.class, customFactory);

        // Act: build a ReadOptionsBuilder and replace its class factories map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.replaceClassFactories(factories);

        // Use reflection to obtain the private field that stores the factories map
        Field field = ReadOptionsBuilder.class.getDeclaredField("classFactories");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, ClassFactory> internalMap = (Map<Class<?>, ClassFactory>) field.get(builder);

        // Assert: the internal map should be the same instance we supplied
        assertSame(
                "The internal classFactories map should be the same instance supplied to replaceClassFactories",
                factories, internalMap);

        // Additionally, verify that the map contains the expected entry and that the factory works
        assertTrue("The internal map should contain the Throwable key", internalMap.containsKey(Throwable.class));
        ClassFactory retrievedFactory = internalMap.get(Throwable.class);
        assertNotNull("Retrieved factory should not be null", retrievedFactory);
        Object created = retrievedFactory.newInstance(Throwable.class, null, null);
        assertTrue("Factory should create a RuntimeException", created instanceof RuntimeException);
        assertEquals("created by custom factory", ((RuntimeException) created).getMessage());
    }
}
