package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.After;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentWriter_7_SDTest {

    /** Simple class used only for this test */
    private static class Dummy {}

    /** Holds the original map entry (if any) so we can restore it after the test */
    private JsonWriter.JsonClassWriter originalEntry = null;

    @After
    public void cleanUp() throws Exception {
        // Restore the static map to its original state to avoid polluting other tests
        Field f = JsonWriter.class.getDeclaredField("PERMANENT_WRITERS");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> map =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) f.get(null);
        if (originalEntry == null) {
            map.remove(Dummy.class);
        } else {
            map.put(Dummy.class, originalEntry);
        }
    }

    @Test
    public void testAddPermanentWriter() throws Exception {
        // Arrange: create a mock writer
        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);

        // Capture any previous entry for Dummy so we can restore it later
        Field f = JsonWriter.class.getDeclaredField("PERMANENT_WRITERS");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> map =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) f.get(null);
        originalEntry = map.get(Dummy.class);

        // Act: add the permanent writer via the builder
        WriteOptionsBuilder.addPermanentWriter(Dummy.class, mockWriter);

        // Assert: the map now contains the entry we added
        JsonWriter.JsonClassWriter storedWriter = map.get(Dummy.class);
        assertNotNull("Permanent writer map should contain an entry for Dummy", storedWriter);
        assertSame("Stored writer should be the same instance that was added", mockWriter, storedWriter);
    }
}
