package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_SBDTest {

    /** Simple class used only for this test. */
    private static class Dummy {}

    @Test
    public void testAddPermanentNonReferenceableClass() {
        // 1. Verify that a freshly‑created ReadOptions treats Dummy as referenceable (i.e., not in the non‑referenceable set).
        ReadOptions before = new ReadOptionsBuilder().build();
        assertTrue("Dummy should be referenceable before adding it permanently",
                before.isReferenceable(Dummy.class));

        // 2. Add Dummy permanently via the static method.
        ReadOptionsBuilder.addPermanentNonReferenceableClass(Dummy.class);

        // 3. Verify that a new ReadOptions instance now treats Dummy as non‑referenceable.
        ReadOptions after = new ReadOptionsBuilder().build();
        assertFalse("Dummy should be non‑referenceable after being added permanently",
                after.isReferenceable(Dummy.class));
    }
}
