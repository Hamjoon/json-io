package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentNonReferenceableClass(Class)}.
 */
public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_SBDTest {

    /** Simple dummy class used for the test. */
    public static class Dummy {}

    /**
     * Helper that extracts the internal {@code nonReferenceableClasses} set from a {@link ReadOptions}
     * instance via reflection. The field is package‑private in the library, so we need to make it
     * accessible for the test.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getNonReferenceableSet(ReadOptions options) throws Exception {
        Field f = ReadOptions.class.getDeclaredField("nonReferenceableClasses");
        f.setAccessible(true);
        return (Set<Class<?>>) f.get(options);
    }

    @Test
    public void testAddPermanentNonReferenceableClass() throws Exception {
        // 1. Verify that a freshly built ReadOptions does NOT contain Dummy in its non‑referenceable set.
        ReadOptions before = new ReadOptionsBuilder().build();
        Set<Class<?>> beforeSet = getNonReferenceableSet(before);
        assertFalse("Dummy should not be present before permanent addition", beforeSet.contains(Dummy.class));

        // 2. Add Dummy permanently.
        ReadOptionsBuilder.addPermanentNonReferenceableClass(Dummy.class);

        // 3. Build a new ReadOptions and verify that Dummy is now present.
        ReadOptions after = new ReadOptionsBuilder().build();
        Set<Class<?>> afterSet = getNonReferenceableSet(after);
        assertThat("Dummy should be present after permanent addition", afterSet, Matchers.hasItem(Dummy.class));

        // 4. Clean up – remove Dummy from the permanent set so other tests are not affected.
        //    The permanent set is a private static field named BASE_NON_REFS.
        Field baseNonRefsField = ReadOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        baseNonRefsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseNonRefs = (Set<Class<?>>) baseNonRefsField.get(null);
        baseNonRefs.remove(Dummy.class);
    }
}
