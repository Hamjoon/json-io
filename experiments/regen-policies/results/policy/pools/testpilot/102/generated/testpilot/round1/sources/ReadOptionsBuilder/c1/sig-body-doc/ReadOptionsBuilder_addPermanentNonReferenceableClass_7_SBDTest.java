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
        // 1. Verify that a freshly‑created ReadOptions does NOT contain Dummy in its non‑referenceable set.
        ReadOptions before = new ReadOptionsBuilder().build();
        assertFalse("Dummy should not be present before adding it permanently",
                before.getNonReferenceableClasses().contains(Dummy.class));

        // 2. Add Dummy permanently via the static method.
        ReadOptionsBuilder.addPermanentNonReferenceableClass(Dummy.class);

        // 3. Verify that a new ReadOptions instance now contains Dummy.
        ReadOptions after = new ReadOptionsBuilder().build();
        assertTrue("Dummy should be present after being added permanently",
                after.getNonReferenceableClasses().contains(Dummy.class));
    }
}
