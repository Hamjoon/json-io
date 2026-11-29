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
            @Override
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
        Map<Class<?>, JsonReader.ClassFactory> resultMap = options.getClassFactories();

        // Assert – the map should contain exactly the custom entry we supplied
        assertEquals("The class factories map should contain exactly one entry", 1, resultMap.size());
        assertTrue("The map should contain the String.class key", resultMap.containsKey(String.class));
        assertSame("The factory instance should be the same as the one supplied",
                stringFactory, resultMap.get(String.class));
    }
}
