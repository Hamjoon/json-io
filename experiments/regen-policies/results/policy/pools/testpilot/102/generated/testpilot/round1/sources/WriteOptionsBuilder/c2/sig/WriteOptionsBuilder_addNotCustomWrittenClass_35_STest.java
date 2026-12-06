package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addNotCustomWrittenClass(Class)}.
 */
public class WriteOptionsBuilder_addNotCustomWrittenClass_35_STest {

    // Simple dummy class used for the test
    private static class Dummy {}

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add the Dummy class as a not‑custom‑written class and build the options
        builder.addNotCustomWrittenClass(Dummy.class);
        Object writeOptions = builder.build();   // the concrete type is WriteOptions (package‑private)

        // Assert: the internal set "notCustomWrittenClasses" contains Dummy.class
        Field field = writeOptions.getClass().getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) field.get(writeOptions);

        assertNotNull("The notCustomWrittenClasses set should not be null", notCustomSet);
        assertTrue("The set should contain the class that was added", notCustomSet.contains(Dummy.class));
    }
}
