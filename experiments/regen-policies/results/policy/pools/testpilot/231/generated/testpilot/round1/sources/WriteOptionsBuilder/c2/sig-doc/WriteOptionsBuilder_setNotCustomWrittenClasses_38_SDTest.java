package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_38_SDTest {

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // First collection – should be stored in the builder
        builder.setNotCustomWrittenClasses(Arrays.asList(String.class, Integer.class));

        // Use reflection to obtain the internal collection that the builder keeps
        Field field = WriteOptionsBuilder.class.getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> stored = (Set<Class<?>>) field.get(builder);

        // Verify that the stored set contains exactly the classes we supplied
        assertNotNull("Internal not‑custom set should not be null", stored);
        assertEquals("Internal set should contain exactly 2 classes", 2, stored.size());
        assertTrue("Set should contain String.class", stored.contains(String.class));
        assertTrue("Set should contain Integer.class", stored.contains(Integer.class));

        // Second collection – should replace the previous contents
        builder.setNotCustomWrittenClasses(Collections.singletonList(Double.class));

        @SuppressWarnings("unchecked")
        Set<Class<?>> storedAfterReplace = (Set<Class<?>>) field.get(builder);
        assertNotNull("Internal not‑custom set should still be non‑null after replace", storedAfterReplace);
        assertEquals("Internal set should now contain exactly 1 class", 1, storedAfterReplace.size());
        assertTrue("Set should contain Double.class after replace", storedAfterReplace.contains(Double.class));
        assertFalse("Set should no longer contain String.class", storedAfterReplace.contains(String.class));
        assertFalse("Set should no longer contain Integer.class", storedAfterReplace.contains(Integer.class));
    }
}
