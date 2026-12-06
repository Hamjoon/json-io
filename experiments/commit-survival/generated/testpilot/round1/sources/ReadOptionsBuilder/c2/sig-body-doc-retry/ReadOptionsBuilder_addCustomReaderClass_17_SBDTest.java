package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomReaderClass_17_SBDTest {

    /** Simple dummy class used as the key for the custom‑reader map. */
    private static class Dummy {}

    @Test
    public void testAddCustomReaderClass() throws Exception {
        // Arrange – create a builder and a dummy custom reader
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // JsonClassReader is not a functional interface in this version of json‑io,
        // so we create an anonymous implementation instead of a lambda.
        JsonReader.JsonClassReader customReader = new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader jsonReader,
                               Map<String, Object> jsonObject,
                               Class<?> type) {
                // a trivial implementation – just return the jsonObject unchanged
                return jsonObject;
            }
        };

        // Act – add the custom reader and capture the returned builder
        ReadOptionsBuilder returned = builder.addCustomReaderClass(Dummy.class, customReader);

        // Assert – the method returns the same builder (fluent API)
        assertSame("addCustomReaderClass should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The 'options' object holds a private Map<Class<?>, JsonReader.JsonClassReader>
        // called 'customReaderClasses'.  Access it via reflection.
        Field mapField = options.getClass().getDeclaredField("customReaderClasses");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> map =
                (Map<Class<?>, JsonReader.JsonClassReader>) mapField.get(options);

        // Verify that the map now contains the entry we added.
        assertTrue("customReaderClasses map should contain the Dummy class",
                map.containsKey(Dummy.class));
        assertSame("The stored custom reader should be the same instance that was added",
                customReader, map.get(Dummy.class));
    }
}
