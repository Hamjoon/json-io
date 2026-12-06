package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentReader_6_SDTest {

    /** Simple dummy class used as a key for the permanent‑reader map. */
    public static class Dummy {}

    @Test
    public void testAddPermanentReader() throws Exception {
        // Arrange – create a mock JsonClassReader
        @SuppressWarnings("unchecked")
        JsonReader.JsonClassReader mockReader = Mockito.mock(JsonReader.JsonClassReader.class);

        // Act – add the permanent reader for Dummy.class
        ReadOptionsBuilder.addPermanentReader(Dummy.class, mockReader);

        // Find the static Map that holds the permanent readers.
        // The exact field name is not part of the public API, so we locate it by type.
        Field mapField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the static Map field in ReadOptionsBuilder", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> permanentMap =
                (Map<Class<?>, JsonReader.JsonClassReader>) mapField.get(null);

        // Assert – the map contains the entry we just added
        assertTrue("Permanent readers map should contain Dummy.class as a key",
                permanentMap.containsKey(Dummy.class));
        assertSame("The stored reader should be the same instance that was added",
                mockReader, permanentMap.get(Dummy.class));
    }
}
