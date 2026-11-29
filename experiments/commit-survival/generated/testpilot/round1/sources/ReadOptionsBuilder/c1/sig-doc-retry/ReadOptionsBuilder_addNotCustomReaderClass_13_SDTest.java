package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNotCustomReaderClass_13_SDTest {

    @Test
    public void testAddNotCustomReaderClass() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a class to the not‑custom‑reader list and capture the returned builder
        ReadOptionsBuilder returned = builder.addNotCustomReaderClass(String.class);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addNotCustomReaderClass should return the same builder instance", builder, returned);

        // Build the ReadOptions instance so we can inspect the internal set
        ReadOptions options = builder.build();

        // Use reflection to inspect the private Set that holds the classes inside ReadOptions
        Field field = ReadOptions.class.getDeclaredField("notCustomReaderClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) field.get(options);

        // Verify that the set now contains the class we added
        assertTrue("The not‑custom‑reader set should contain String.class", notCustomSet.contains(String.class));

        // Add a second class and verify both are present
        builder.addNotCustomReaderClass(Integer.class);
        // Re‑build to get the updated set
        options = builder.build();
        notCustomSet = (Set<Class<?>>) field.get(options);

        assertTrue("The not‑custom‑reader set should contain Integer.class", notCustomSet.contains(Integer.class));
        assertEquals("The set should contain exactly two entries", 2, notCustomSet.size());
    }
}
