package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonReferenceableClass_46_STest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Create a fresh builder and add a non‑referenceable class
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addNonReferenceableClass(String.class);

        // The method should be fluent – it must return the same builder instance
        assertSame("addNonReferenceableClass should return the same builder for chaining",
                builder, returned);

        // Build the WriteOptions instance
        WriteOptions options = builder.build();

        // Use reflection to obtain the private Set that holds the non‑referenceable classes
        Field nrField = WriteOptions.class.getDeclaredField("nonReferenceableClasses");
        nrField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nrSet = (Set<Class<?>>) nrField.get(options);

        // Verify that the set was created and contains the class we added
        assertNotNull("nonReferenceableClasses set should not be null", nrSet);
        assertTrue("nonReferenceableClasses should contain String.class",
                nrSet.contains(String.class));

        // Add another class and verify that both are present after rebuilding
        builder.addNonReferenceableClass(Integer.class);
        WriteOptions options2 = builder.build();
        @SuppressWarnings("unchecked")
        Set<Class<?>> nrSet2 = (Set<Class<?>>) nrField.get(options2);
        assertTrue("nonReferenceableClasses should contain String.class after second add",
                nrSet2.contains(String.class));
        assertTrue("nonReferenceableClasses should contain Integer.class after second add",
                nrSet2.contains(Integer.class));
    }
}
