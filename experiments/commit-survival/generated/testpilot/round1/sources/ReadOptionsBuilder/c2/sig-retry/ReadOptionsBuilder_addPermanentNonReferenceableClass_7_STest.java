package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_STest {

    @Test
    public void testAddPermanentNonReferenceableClass() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add two classes to the permanent non‑referenceable list
        builder.addPermanentNonReferenceableClass(String.class);
        builder.addPermanentNonReferenceableClass(Integer.class);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the options contain exactly the classes we added
        // The correct accessor in the current library version is
        // getPermanentNonReferenceableClassSet()
        Set<Class<?>> permanentSet = options.getPermanentNonReferenceableClassSet();
        assertNotNull("Permanent non‑referenceable set should not be null", permanentSet);
        assertEquals("Set should contain exactly two entries", 2, permanentSet.size());
        assertTrue("Set should contain String.class", permanentSet.contains(String.class));
        assertTrue("Set should contain Integer.class", permanentSet.contains(Integer.class));
    }
}
