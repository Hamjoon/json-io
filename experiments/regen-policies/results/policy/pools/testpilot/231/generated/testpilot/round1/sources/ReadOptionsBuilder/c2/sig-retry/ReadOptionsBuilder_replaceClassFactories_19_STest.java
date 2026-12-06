package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.util.io.JsonObject;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceClassFactories_19_STest {

    // Simple stub implementation of JsonReader.ClassFactory for testing purposes.
    private static class DummyFactory implements JsonReader.ClassFactory {
        @Override
        public Object newInstance(JsonReader reader, JsonObject jsonObject) {
            // Return a dummy object; the actual value is irrelevant for this test.
            return new Object();
        }
    }

    @Test
    public void testReplaceClassFactories() {
        // Create a builder with its default configuration.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify that the builder initially has some default factories (sanity check).
        ReadOptions defaultOptions = builder.build();
        Map<Class<?>, JsonReader.ClassFactory> defaultFactories = defaultOptions.getClassFactories();
        assertNotNull("Default factories map should not be null", defaultFactories);
        assertTrue("Default factories should contain at least one entry", !defaultFactories.isEmpty());

        // Prepare a new map of factories to replace the defaults.
        Map<Class<?>, JsonReader.ClassFactory> newFactories = new HashMap<>();
        newFactories.put(String.class, new DummyFactory());
        newFactories.put(Integer.class, new DummyFactory());

        // Call replaceClassFactories and verify the fluent API returns the same builder.
        ReadOptionsBuilder returnedBuilder = builder.replaceClassFactories(newFactories);
        assertSame("replaceClassFactories should return the same builder instance", builder, returnedBuilder);

        // Build the options after replacement and inspect the factories map.
        ReadOptions replacedOptions = builder.build();
        Map<Class<?>, JsonReader.ClassFactory> resultFactories = replacedOptions.getClassFactories();

        // The resulting factories map should exactly match the map we supplied.
        assertEquals("Factories map size should match the supplied map size",
                newFactories.size(), resultFactories.size());

        // Verify each entry is the same instance we put in.
        assertSame("String factory should be the one we supplied",
                newFactories.get(String.class), resultFactories.get(String.class));
        assertSame("Integer factory should be the one we supplied",
                newFactories.get(Integer.class), resultFactories.get(Integer.class));

        // Ensure that a default factory (e.g., for Throwable) is no longer present.
        // The default factory for Throwable is implemented by the class ThrowableFactory.
        assertFalse("Default factories should have been replaced",
                resultFactories.containsKey(ThrowableFactory.class));
    }
}
