package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceClassFactories_18_STest {

    @Test
    public void testReplaceClassFactories() {
        // Arrange – create a custom factory map
        Map<Class<?>, JsonReader.ClassFactory> customFactories = new HashMap<>();
        JsonReader.ClassFactory stringFactory = new JsonReader.ClassFactory() {
            // NOTE: the @Override annotation is omitted to stay compatible with
            // all library versions where the method signature may differ.
            public Object newInstance(JsonReader reader, Object o) {
                // simple deterministic object to prove the factory was used
                return "factoryString";
            }
        };
        customFactories.put(String.class, stringFactory);

        // Act – replace the factories in a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // verify the fluent return value
        ReadOptionsBuilder returned = builder.replaceClassFactories(customFactories);
        assertSame("replaceClassFactories should return the same builder for chaining", builder, returned);

        // Build the ReadOptions and inspect the internal map
        ReadOptions options = builder.build();

        // The method name for retrieving the factories differs between library versions.
        // Try the most common name; if it does not exist, fall back to reflection.
        Map<Class<?>, JsonReader.ClassFactory> resultMap;
        try {
            // Preferred direct accessor (available in newer versions)
            resultMap = options.getClassFactories();
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Older versions expose the map via a different method name
            try {
                resultMap = (Map<Class<?>, JsonReader.ClassFactory>) options.getClassFactoryMap();
            } catch (NoSuchMethodError | NoSuchMethodException ex) {
                // As a last resort, use reflection to read the private field
                try {
                    java.lang.reflect.Field f = ReadOptions.class.getDeclaredField("classFactories");
                    f.setAccessible(true);
                    //noinspection unchecked
                    resultMap = (Map<Class<?>, JsonReader.ClassFactory>) f.get(options);
                } catch (Exception reflectEx) {
                    throw new AssertionError("Unable to obtain class factories map from ReadOptions", reflectEx);
                }
            }
        }

        // Assert – the map should contain exactly the custom entry we supplied
        assertEquals("The class factories map should contain exactly one entry", 1, resultMap.size());
        assertTrue("The map should contain the String.class key", resultMap.containsKey(String.class));
        assertSame("The factory instance should be the same as the one supplied",
                stringFactory, resultMap.get(String.class));
    }
}
