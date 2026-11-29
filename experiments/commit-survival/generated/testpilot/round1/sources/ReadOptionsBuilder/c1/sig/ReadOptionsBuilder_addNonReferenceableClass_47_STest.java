package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNonReferenceableClass_47_STest {

    // Simple dummy class used for the test
    private static class Dummy {}

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Call the method under test and verify fluent return
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(Dummy.class);
        assertSame("addNonReferenceableClass should return the same builder for chaining", builder, returned);

        // Build the options and inspect the internal nonReferenceableClasses set via reflection
        ReadOptions options = builder.build();

        // The field name in ReadOptions is "nonReferenceableClasses" (as per json‑io source)
        Field field = ReadOptions.class.getDeclaredField("nonReferenceableClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) field.get(options);

        // Verify that the set contains the class we added
        assertNotNull("nonReferenceableClasses set should not be null", nonRefSet);
        assertTrue("The set should contain Dummy.class after adding", nonRefSet.contains(Dummy.class));

        // Adding the same class again must not create duplicates (set semantics)
        builder.addNonReferenceableClass(Dummy.class);
        ReadOptions optionsAfterDuplicate = builder.build();
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSetAfterDup = (Set<Class<?>>) field.get(optionsAfterDuplicate);
        assertEquals("Set size should remain 1 after adding the same class again", 1, nonRefSetAfterDup.size());
    }
}
