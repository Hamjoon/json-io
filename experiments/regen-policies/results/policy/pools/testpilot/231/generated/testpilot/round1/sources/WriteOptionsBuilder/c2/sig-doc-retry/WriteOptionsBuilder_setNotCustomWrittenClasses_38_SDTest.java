package com.cedarsoftware.io;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_38_SDTest {

    @Test
    public void testSetNotCustomWrittenClasses() {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // First collection – should be stored in the built options
        builder.setNotCustomWrittenClasses(Arrays.asList(String.class, Integer.class));

        // Build the options and obtain the internal set via the public accessor
        WriteOptions options = builder.build();
        Set<Class<?>> stored = options.getNotCustomWrittenClasses();

        // Verify that the stored set contains exactly the classes we supplied
        assertNotNull("Internal not‑custom set should not be null", stored);
        assertEquals("Internal set should contain exactly 2 classes", 2, stored.size());
        assertTrue("Set should contain String.class", stored.contains(String.class));
        assertTrue("Set should contain Integer.class", stored.contains(Integer.class));

        // Second collection – should replace the previous contents
        builder.setNotCustomWrittenClasses(Collections.singletonList(Double.class));

        // Build again and verify the new contents
        WriteOptions optionsAfterReplace = builder.build();
        Set<Class<?>> storedAfterReplace = optionsAfterReplace.getNotCustomWrittenClasses();

        assertNotNull("Internal not‑custom set should still be non‑null after replace", storedAfterReplace);
        assertEquals("Internal set should now contain exactly 1 class", 1, storedAfterReplace.size());
        assertTrue("Set should contain Double.class after replace", storedAfterReplace.contains(Double.class));
        assertFalse("Set should no longer contain String.class", storedAfterReplace.contains(String.class));
        assertFalse("Set should no longer contain Integer.class", storedAfterReplace.contains(Integer.class));
    }
}
