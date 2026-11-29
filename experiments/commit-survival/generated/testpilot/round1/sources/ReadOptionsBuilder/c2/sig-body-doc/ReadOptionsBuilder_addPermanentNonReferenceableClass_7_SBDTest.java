package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_SBDTest {

    /** Simple dummy class used only for this test */
    private static class Dummy {}

    @Test
    public void testAddPermanentNonReferenceableClass() throws Exception {
        // 1. Verify that a freshly built ReadOptions does NOT contain Dummy in its permanent list.
        ReadOptions before = new ReadOptionsBuilder().build();
        Set<Class<?>> beforeSet = before.getNonReferenceableClasses();
        assertFalse("Dummy should not be present before permanent registration", beforeSet.contains(Dummy.class));

        // 2. Register Dummy permanently.
        ReadOptionsBuilder.addPermanentNonReferenceableClass(Dummy.class);

        // 3. Verify that a NEW ReadOptions instance now contains Dummy.
        ReadOptions after = new ReadOptionsBuilder().build();
        Set<Class<?>> afterSet = after.getNonReferenceableClasses();
        assertTrue("Dummy should be present after permanent registration", afterSet.contains(Dummy.class));

        // 4. Clean‑up: remove Dummy from the static permanent set so other tests are not affected.
        //    The static field is named BASE_NON_REFS in the source comment.
        Field baseNonRefsField = ReadOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        baseNonRefsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> baseNonRefs = (Set<Class<?>>) baseNonRefsField.get(null);
        baseNonRefs.remove(Dummy.class);
    }
}
