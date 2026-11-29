package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentNonReferenceableClass(Class)}.
 */
public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_STest {

    /** Simple class used as a marker for the test. */
    public static class Dummy {}

    @Test
    public void testAddPermanentNonReferenceableClass() throws Exception {
        // Arrange – create a builder and a dummy class reference
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> dummyClass = Dummy.class;

        // Act – add the dummy class as a permanent non‑referenceable class and build the options
        builder.addPermanentNonReferenceableClass(dummyClass);
        ReadOptions options = builder.build();

        // Assert – the built ReadOptions must contain the dummy class in its permanent set.
        // The ReadOptions class does not expose the set publicly, so we use reflection.
        Field field = ReadOptions.class.getDeclaredField("permanentNonReferenceableClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) field.get(options);

        assertNotNull("The permanent non‑referenceable set should not be null", permanentSet);
        assertTrue("The set should contain the class added via the builder",
                permanentSet.contains(dummyClass));
    }
}
