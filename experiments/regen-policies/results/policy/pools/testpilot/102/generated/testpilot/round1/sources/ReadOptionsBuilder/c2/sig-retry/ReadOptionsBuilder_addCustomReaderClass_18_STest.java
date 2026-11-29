package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomReaderClass_18_STest {

    // Simple dummy class used as a key for the custom reader map
    private static class Dummy {}

    @Test
    public void testAddCustomReaderClass() throws Exception {
        // Arrange – create a builder and a dummy custom reader
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // JsonClassReader is not a functional interface, so we must use an anonymous class
        JsonReader.JsonClassReader dummyReader = new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader jsonReader,
                               Map<String, Object> jsonObject,
                               Class<?> type) {
                // For the purpose of this test the implementation can simply return null
                return null;
            }
        };

        // Act – add the custom reader and capture the returned builder
        ReadOptionsBuilder returnedBuilder = builder.addCustomReaderClass(Dummy.class, dummyReader);

        // Assert – the returned builder is the same instance (fluent API)
        assertSame("addCustomReaderClass should return the same builder instance", builder, returnedBuilder);

        // Use reflection to inspect the private customReaders map inside the builder
        Field customReadersField = ReadOptionsBuilder.class.getDeclaredField("customReaders");
        customReadersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> customReaders =
                (Map<Class<?>, JsonReader.JsonClassReader>) customReadersField.get(builder);

        // Verify that the map contains the entry we added
        assertNotNull("customReaders map should not be null", customReaders);
        assertTrue("customReaders should contain the Dummy class as a key", customReaders.containsKey(Dummy.class));
        assertEquals("The stored custom reader should be the one we added", dummyReader, customReaders.get(Dummy.class));
    }
}
