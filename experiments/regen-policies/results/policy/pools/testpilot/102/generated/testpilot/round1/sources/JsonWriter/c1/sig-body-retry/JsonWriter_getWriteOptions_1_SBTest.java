package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Method;

/**
 * Test that {@code JsonWriter#getWriteOptions()} never returns {@code null}
 * and that repeated calls return the exact same instance.
 *
 * The test uses reflection to avoid a direct compile‑time dependency on the
 * {@code WriteOptions} type, which may be package‑private or renamed in different
 * library versions.
 */
public class JsonWriter_getWriteOptions_1_SBTest {

    @Test
    public void testGetWriteOptions() throws Exception {
        // Arrange: create a JsonWriter backed by a ByteArrayOutputStream
        ByteArrayOutputStream backing = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(backing);

        // Act: obtain the getWriteOptions method via reflection and invoke it
        Method getWriteOptions = JsonWriter.class.getMethod("getWriteOptions");
        Object first = getWriteOptions.invoke(writer);

        // Assert: the returned object is not null
        assertNotNull("JsonWriter#getWriteOptions() should never return null", first);

        // Assert: subsequent calls return the same instance
        Object second = getWriteOptions.invoke(writer);
        assertSame("JsonWriter#getWriteOptions() should return the same instance on repeated calls",
                first, second);
    }
}
