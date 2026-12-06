package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNotCustomReaderClass_14_STest {

    @Test
    public void testAddNotCustomReaderClass() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a class that should be treated as a non‑custom reader
        ReadOptionsBuilder returned = builder.addNotCustomReaderClass(String.class);

        // Assert: the builder returns itself for fluent chaining
        assertSame("addNotCustomReaderClass should return the same builder instance", builder, returned);

        // Build the ReadOptions
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);

        // Verify the internal set contains the added class.
        // The ReadOptions API does not expose a public accessor for this set,
        // so we obtain it via reflection.
        Field field = ReadOptions.class.getDeclaredField("notCustomReaderClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomReaderClasses = (Set<Class<?>>) field.get(options);

        assertNotNull("Internal not‑custom reader class set should not be null", notCustomReaderClasses);
        assertTrue("The not‑custom reader class set should contain String.class",
                notCustomReaderClasses.contains(String.class));
    }
}
