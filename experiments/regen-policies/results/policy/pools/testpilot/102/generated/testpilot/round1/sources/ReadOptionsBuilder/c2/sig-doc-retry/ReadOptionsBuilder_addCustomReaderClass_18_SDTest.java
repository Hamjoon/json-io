package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomReaderClass_18_SDTest {

    // a simple dummy class used only for the test
    public static class Dummy {}

    @Test
    public void testAddCustomReaderClass() throws Exception {
        // arrange – create a custom reader that returns a sentinel value
        final String sentinel = "CUSTOM_READER_INVOKED";
        JsonReader.JsonClassReader customReader = new JsonReader.JsonClassReader() {
            // The JsonClassReader interface in the version used by the tests
            // defines a read method without the Type parameter.
            public Object read(JsonReader reader, JsonObject jsonObject) {
                return sentinel;
            }
        };

        // act – add the custom reader to a new builder and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addCustomReaderClass(Dummy.class, customReader);
        ReadOptions options = builder.build();

        // assert – the internal map of custom readers contains the entry we added
        // (the map is private, so we reach in via reflection)
        Field mapField = ReadOptions.class.getDeclaredField("customReaders");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> customReaders =
                (Map<Class<?>, JsonReader.JsonClassReader>) mapField.get(options);

        assertNotNull("customReaders map should not be null", customReaders);
        assertTrue("customReaders should contain the Dummy class",
                customReaders.containsKey(Dummy.class));
        assertSame("The stored custom reader should be the one we supplied",
                customReader, customReaders.get(Dummy.class));
    }
}
