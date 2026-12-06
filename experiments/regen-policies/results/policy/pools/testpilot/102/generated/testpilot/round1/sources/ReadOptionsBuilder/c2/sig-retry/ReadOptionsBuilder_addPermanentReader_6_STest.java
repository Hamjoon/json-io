package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentReader_6_STest {

    @Test
    public void testAddPermanentReader() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // a dummy class to associate with a permanent reader
        class Dummy {}

        // mock JsonClassReader that will be registered permanently
        JsonReader.JsonClassReader mockReader = Mockito.mock(JsonReader.JsonClassReader.class);

        // obtain the private static map that holds permanent readers.
        // The exact field name may differ between library versions, so we locate it
        // dynamically by looking for a static Map field whose name contains "permanent".
        Field permanentField = null;
        for (Field f : JsonReader.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())
                    && java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    && f.getName().toLowerCase().contains("permanent")) {
                permanentField = f;
                break;
            }
        }
        assertNotNull("Could not locate the permanent readers map in JsonReader", permanentField);
        permanentField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> permanentReaders =
                (Map<Class<?>, JsonReader.JsonClassReader>) permanentField.get(null);

        // remember any previous registration for cleanup
        JsonReader.JsonClassReader previous = permanentReaders.get(Dummy.class);

        try {
            // ----- Act ---------------------------------------------------------
            // register the mock reader permanently via the builder API
            ReadOptionsBuilder.addPermanentReader(Dummy.class, mockReader);

            // ----- Assert ------------------------------------------------------
            // the map must now contain the mock reader for Dummy.class
            assertTrue("permanentReaders should contain the Dummy class",
                    permanentReaders.containsKey(Dummy.class));
            assertSame("The stored reader must be the mock we added",
                    mockReader, permanentReaders.get(Dummy.class));
        } finally {
            // ----- Cleanup ------------------------------------------------------
            // restore the original state to avoid side‑effects for other tests
            if (previous != null) {
                permanentReaders.put(Dummy.class, previous);
            } else {
                permanentReaders.remove(Dummy.class);
            }
        }
    }
}
