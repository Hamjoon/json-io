package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentReader_6_STest {

    // a simple dummy class to use as a key in the permanent‑reader map
    private static class Dummy {}

    @Test
    public void testAddPermanentReader() throws Exception {
        // arrange – create a builder and a dummy reader implementation
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        JsonReader.JsonClassReader dummyReader = (jsonReader, jsonObject, type) -> null;

        // act – add the permanent reader for the Dummy class and build the options
        builder.addPermanentReader(Dummy.class, dummyReader);
        ReadOptions options = builder.build();

        // assert – use reflection to obtain the internal permanent‑readers map and verify it contains the entry
        Field mapField = options.getClass().getDeclaredField("permanentReaders");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> permanentReaders =
                (Map<Class<?>, JsonReader.JsonClassReader>) mapField.get(options);

        assertNotNull("Permanent readers map should not be null", permanentReaders);
        assertTrue("Map should contain the Dummy class as a key", permanentReaders.containsKey(Dummy.class));
        assertSame("The stored reader should be the same instance that was added",
                dummyReader, permanentReaders.get(Dummy.class));
    }
}
