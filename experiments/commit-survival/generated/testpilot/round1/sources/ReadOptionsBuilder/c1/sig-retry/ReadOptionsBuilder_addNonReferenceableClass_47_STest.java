package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNonReferenceableClass_47_STest {

    // Simple dummy class used for the test
    private static class Dummy {}

    /**
     * Helper that extracts the {@code nonReferenceableClasses} set from a {@link ReadOptions}
     * instance.  The implementation of {@code ReadOptions} may expose the set via a public
     * getter or as a private field – this method works with either approach.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getNonReferenceableSet(ReadOptions options) throws Exception {
        // First try a public getter (the library provides one in newer versions)
        try {
            Method getter = ReadOptions.class.getMethod("getNonReferenceableClasses");
            return (Set<Class<?>>) getter.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // Fall back to direct field access (used in older versions)
            Field field = ReadOptions.class.getDeclaredField("nonReferenceableClasses");
            field.setAccessible(true);
            return (Set<Class<?>>) field.get(options);
        }
    }

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Call the method under test and verify fluent return
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(Dummy.class);
        assertSame("addNonReferenceableClass should return the same builder for chaining", builder, returned);

        // Build the options and inspect the internal nonReferenceableClasses set
        ReadOptions options = builder.build();

        Set<Class<?>> nonRefSet = getNonReferenceableSet(options);

        // Verify that the set contains the class we added
        assertNotNull("nonReferenceableClasses set should not be null", nonRefSet);
        assertTrue("The set should contain Dummy.class after adding", nonRefSet.contains(Dummy.class));

        // Adding the same class again must not create duplicates (set semantics)
        builder.addNonReferenceableClass(Dummy.class);
        ReadOptions optionsAfterDuplicate = builder.build();
        Set<Class<?>> nonRefSetAfterDup = getNonReferenceableSet(optionsAfterDuplicate);
        assertEquals("Set size should remain 1 after adding the same class again", 1, nonRefSetAfterDup.size());
    }
}
