package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomReaderClass_18_SBDTest {

    // a simple dummy class to use as a key in the custom‑reader map
    private static class Dummy {}

    @Test
    public void testAddCustomReaderClass() throws Exception {
        // arrange – create a builder and a dummy custom reader
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        JsonReader.JsonClassReader customReader = new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader json, Class<?> targetClass, ReadOptions options) {
                // a trivial implementation that just returns a new instance of the target class
                try {
                    return targetClass.getDeclaredConstructor().newInstance();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        };

        // act – add the custom reader and build the options object
        ReadOptionsBuilder returned = builder.addCustomReaderClass(Dummy.class, customReader);
        assertSame("addCustomReaderClass should return the same builder for chaining", builder, returned);

        ReadOptions options = builder.build();

        // assert – the internal map must contain the entry we added
        Field mapField = options.getClass().getDeclaredField("customReaderClasses");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> map =
                (Map<Class<?>, JsonReader.JsonClassReader>) mapField.get(options);

        assertNotNull("customReaderClasses map should not be null", map);
        assertTrue("Map should contain the Dummy class as a key", map.containsKey(Dummy.class));
        assertSame("The stored custom reader must be the same instance that was added",
                customReader, map.get(Dummy.class));
    }
}
