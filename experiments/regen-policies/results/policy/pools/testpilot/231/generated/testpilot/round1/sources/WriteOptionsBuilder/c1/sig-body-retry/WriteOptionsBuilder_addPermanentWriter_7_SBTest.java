package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import java.lang.reflect.Field;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentWriter_7_SBTest {

    @Test
    public void testAddPermanentWriter() throws Exception {
        // Arrange – pick a test class and a dummy writer
        final Class<?> testClass = String.class; // any class will do

        JsonWriter.JsonClassWriter dummyWriter = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter writer, WriteOptions options) {
                // no‑op writer for testing
            }
        };

        // Access the private static BASE_WRITERS map via reflection
        Field baseWritersField = WriteOptionsBuilder.class.getDeclaredField("BASE_WRITERS");
        baseWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> baseWriters =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) baseWritersField.get(null);

        // Preserve any existing entry for the test class so we can restore it later
        JsonWriter.JsonClassWriter previous = baseWriters.get(testClass);
        try {
            // Ensure the map does not already contain our test entry
            baseWriters.remove(testClass);
            assertFalse("Map should not contain the test class before adding", baseWriters.containsKey(testClass));

            // Act – add the permanent writer
            WriteOptionsBuilder.addPermanentWriter(testClass, dummyWriter);

            // Assert – the map now contains the entry and the value is exactly our dummy writer
            assertTrue("Map should contain the test class after adding", baseWriters.containsKey(testClass));
            assertSame("Stored writer should be the same instance that was added", dummyWriter, baseWriters.get(testClass));

            // Act – add a second writer for the same class to verify replacement
            JsonWriter.JsonClassWriter secondWriter = new JsonWriter.JsonClassWriter() {
                @Override
                public void write(Object obj, JsonWriter writer, WriteOptions options) {
                    // another no‑op writer
                }
            };
            WriteOptionsBuilder.addPermanentWriter(testClass, secondWriter);

            // Assert – the map still contains the key but now points to the second writer
            assertSame("Writer should be replaced with the second instance", secondWriter, baseWriters.get(testClass));
        } finally {
            // Cleanup – restore original state to avoid side effects for other tests
            if (previous != null) {
                baseWriters.put(testClass, previous);
            } else {
                baseWriters.remove(testClass);
            }
        }
    }
}
