package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.ModifierMaskFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public class ModifierMaskFilter_filter_1_SBTest {

    // Simple class with fields of various modifiers for testing
    private static class TestClass {
        public int publicField;
        private int privateField;
        protected static int protectedStaticField;
        static final int packageStaticFinalField = 0;
    }

    @Test
    public void testFilter() throws Exception {
        // Mask that matches only PUBLIC modifiers
        ModifierMaskFilter publicMaskFilter = new ModifierMaskFilter(Modifier.PUBLIC);
        Field pub = TestClass.class.getDeclaredField("publicField");
        Field priv = TestClass.class.getDeclaredField("privateField");
        Field protStatic = TestClass.class.getDeclaredField("protectedStaticField");
        Field pkgStaticFinal = TestClass.class.getDeclaredField("packageStaticFinalField");

        // publicField has PUBLIC modifier → should pass
        assertTrue("publicField should be accepted by PUBLIC mask", publicMaskFilter.filter(pub));
        // privateField does NOT have PUBLIC modifier → should be rejected
        assertFalse("privateField should be rejected by PUBLIC mask", publicMaskFilter.filter(priv));
        // protectedStaticField does NOT have PUBLIC modifier → should be rejected
        assertFalse("protectedStaticField should be rejected by PUBLIC mask", publicMaskFilter.filter(protStatic));
        // packageStaticFinalField is package‑private (no PUBLIC) → should be rejected
        assertFalse("packageStaticFinalField should be rejected by PUBLIC mask", publicMaskFilter.filter(pkgStaticFinal));

        // Mask that matches PRIVATE or PROTECTED modifiers
        int privateOrProtectedMask = Modifier.PRIVATE | Modifier.PROTECTED;
        ModifierMaskFilter privProtMaskFilter = new ModifierMaskFilter(privateOrProtectedMask);

        // privateField has PRIVATE → should pass
        assertTrue("privateField should be accepted by PRIVATE|PROTECTED mask", privProtMaskFilter.filter(priv));
        // protectedStaticField has PROTECTED → should pass
        assertTrue("protectedStaticField should be accepted by PRIVATE|PROTECTED mask", privProtMaskFilter.filter(protStatic));
        // publicField does NOT have PRIVATE or PROTECTED → should be rejected
        assertFalse("publicField should be rejected by PRIVATE|PROTECTED mask", privProtMaskFilter.filter(pub));
        // packageStaticFinalField has neither PRIVATE nor PROTECTED → should be rejected
        assertFalse("packageStaticFinalField should be rejected by PRIVATE|PROTECTED mask", privProtMaskFilter.filter(pkgStaticFinal));
    }
}
