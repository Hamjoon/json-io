package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomReaderClass_17_SDTest {

    // a simple dummy class used as the key for the custom reader
    private static class Dummy {}

    @Test
    public void testAddCustomReaderClass() throws Exception {
        // arrange – create a builder and a custom reader implementation
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        JsonReader.JsonClassReader customReader = new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader jsonReader,
                               Map<String, Object> jsonObject,
                               Class<?> targetClass) {
                // simply return a new instance of the target class (for test purposes)
                try {
                    return targetClass.getDeclaredConstructor().newInstance();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        };

        // act – add the custom reader and capture the returned builder
        ReadOptionsBuilder returned = builder.addCustomReaderClass(Dummy.class, customReader);

        // assert – the returned builder is the same instance (fluent API)
        assertSame("addCustomReaderClass should return the same builder instance", builder, returned);

        // use reflection to obtain the private map that stores custom readers
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("customReaders");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> customReaders =
                (Map<Class<?>, JsonReader.JsonClassReader>) mapField.get(builder);

        // verify that the map now contains the entry we added
        assertNotNull("customReaders map should not be null", customReaders);
        assertTrue("customReaders should contain the Dummy class as a key", customReaders.containsKey(Dummy.class));
        assertSame("The stored custom reader should be the same instance that was added",
                customReader, customReaders.get(Dummy.class));
    }
}
