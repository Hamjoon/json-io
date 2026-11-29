package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentWriter_7_SBDTest {

    /** Simple class used only for the test */
    static class DummyClass { }

    @Test
    public void testAddPermanentWriter() throws Exception {
        // Arrange – create a dummy writer. JsonClassWriter has no abstract methods, so we can instantiate it with an anonymous class.
        JsonWriter.JsonClassWriter dummyWriter = new JsonWriter.JsonClassWriter() {
            // No methods to implement; this is just a placeholder instance.
        };

        // Act – add the writer permanently
        WriteOptionsBuilder.addPermanentWriter(DummyClass.class, dummyWriter);

        // Use reflection to obtain the private static BASE_WRITERS map
        Field baseWritersField = WriteOptionsBuilder.class.getDeclaredField("BASE_WRITERS");
        baseWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> baseWriters =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) baseWritersField.get(null);

        try {
            // Assert – the map contains the entry we just added
            assertTrue("BASE_WRITERS should contain DummyClass", baseWriters.containsKey(DummyClass.class));
            assertSame("The stored writer must be the same instance that was added",
                    dummyWriter, baseWriters.get(DummyClass.class));
        } finally {
            // Clean‑up – remove the test entry so other tests are not affected
            baseWriters.remove(DummyClass.class);
        }
    }
}
