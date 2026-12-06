package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentReader_6_STest {

    @Test
    public void testAddPermanentReader() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – obtain the private static PERMANENT_READERS map and clear it
        // -----------------------------------------------------------------
        Field field = JsonReader.class.getDeclaredField("PERMANENT_READERS");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> permanentReaders =
                (Map<Class<?>, JsonReader.JsonClassReader>) field.get(null);
        permanentReaders.clear();

        // Dummy class to be used as the key
        class Dummy {}

        // A JsonClassReader implementation – it does not need to do anything for this test
        JsonReader.JsonClassReader dummyReader = new JsonReader.JsonClassReader() {
            // No abstract methods to implement; the instance is only stored in the map.
        };

        // -----------------------------------------------------------------
        // Act – add the permanent reader via the builder
        // -----------------------------------------------------------------
        new ReadOptionsBuilder().addPermanentReader(Dummy.class, dummyReader);

        // -----------------------------------------------------------------
        // Assert – the map contains the entry and the stored reader is the same
        // -----------------------------------------------------------------
        assertTrue("PERMANENT_READERS should contain the Dummy class after addPermanentReader",
                permanentReaders.containsKey(Dummy.class));
        assertSame("The stored JsonClassReader must be the exact instance supplied",
                dummyReader, permanentReaders.get(Dummy.class));
    }
}
