package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.ModifierMaskFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ModifierMaskFilter_filter_1_SBTest {

    // Helper class containing fields with various modifiers for testing
    private static class TestClass {
        public int publicField;
        private int privateField;
        protected int protectedField;
        static int staticField;
        final int finalField = 0;
        volatile int volatileField;
        transient int transientField;
        public static final int publicStaticFinalField = 0;

        // added for combined‑mask testing
        private static int privateStaticField;
    }

    @Test
    public void testFilter() throws Exception {
        // Obtain Field objects for each declared field
        Field publicFld = TestClass.class.getDeclaredField("publicField");
        Field privateFld = TestClass.class.getDeclaredField("privateField");
        Field protectedFld = TestClass.class.getDeclaredField("protectedField");
        Field staticFld = TestClass.class.getDeclaredField("staticField");
        Field finalFld = TestClass.class.getDeclaredField("finalField");
        Field volatileFld = TestClass.class.getDeclaredField("volatileField");
        Field transientFld = TestClass.class.getDeclaredField("transientField");
        Field pubStatFinalFld = TestClass.class.getDeclaredField("publicStaticFinalField");
        Field privateStaticFld = TestClass.class.getDeclaredField("privateStaticField");

        // 1. Mask for PUBLIC modifier – should match only public fields
        ModifierMaskFilter publicMaskFilter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertTrue("publicField should match PUBLIC mask", publicMaskFilter.filter(publicFld));
        assertFalse("privateField should not match PUBLIC mask", publicMaskFilter.filter(privateFld));
        assertFalse("protectedField should not match PUBLIC mask", publicMaskFilter.filter(protectedFld));
        assertFalse("staticField should not match PUBLIC mask", publicMaskFilter.filter(staticFld));
        assertFalse("finalField should not match PUBLIC mask", publicMaskFilter.filter(finalFld));

        // 2. Mask for STATIC modifier – should match any static field regardless of visibility
        ModifierMaskFilter staticMaskFilter = new ModifierMaskFilter(Modifier.STATIC);
        assertTrue("staticField should match STATIC mask", staticMaskFilter.filter(staticFld));
        assertTrue("publicStaticFinalField should match STATIC mask", staticMaskFilter.filter(pubStatFinalFld));
        assertTrue("privateStaticField should match STATIC mask", staticMaskFilter.filter(privateStaticFld));
        assertFalse("publicField should not match STATIC mask", staticMaskFilter.filter(publicFld));

        // 3. Combined mask for PRIVATE | STATIC – should match a field that has either PRIVATE or STATIC
        // (the filter implementation treats the mask as “any of these bits”, not “all of these bits”)
        ModifierMaskFilter privateStaticMaskFilter = new ModifierMaskFilter(Modifier.PRIVATE | Modifier.STATIC);
        assertTrue("privateField should match PRIVATE|STATIC mask (has PRIVATE)", privateStaticMaskFilter.filter(privateFld));
        assertTrue("staticField should match PRIVATE|STATIC mask (has STATIC)", privateStaticMaskFilter.filter(staticFld));
        assertTrue("privateStaticField should match PRIVATE|STATIC mask (has both)", privateStaticMaskFilter.filter(privateStaticFld));
        assertFalse("publicField should not match PRIVATE|STATIC mask", privateStaticMaskFilter.filter(publicFld));

        // 4. Mask for FINAL modifier – should match any final field
        ModifierMaskFilter finalMaskFilter = new ModifierMaskFilter(Modifier.FINAL);
        assertTrue("finalField should match FINAL mask", finalMaskFilter.filter(finalFld));
        assertTrue("publicStaticFinalField should match FINAL mask", finalMaskFilter.filter(pubStatFinalFld));
        assertFalse("publicField should not match FINAL mask", finalMaskFilter.filter(publicFld));

        // 5. Mask for VOLATILE modifier – should match volatile fields
        ModifierMaskFilter volatileMaskFilter = new ModifierMaskFilter(Modifier.VOLATILE);
        assertTrue("volatileField should match VOLATILE mask", volatileMaskFilter.filter(volatileFld));
        assertFalse("publicField should not match VOLATILE mask", volatileMaskFilter.filter(publicFld));

        // 6. Mask for TRANSIENT modifier – should match transient fields
        ModifierMaskFilter transientMaskFilter = new ModifierMaskFilter(Modifier.TRANSIENT);
        assertTrue("transientField should match TRANSIENT mask", transientMaskFilter.filter(transientFld));
        assertFalse("publicField should not match TRANSIENT mask", transientMaskFilter.filter(publicFld));
    }
}
