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
        assertFalse("publicField should not match STATIC mask", staticMaskFilter.filter(publicFld));

        // 3. Combined mask for PRIVATE | STATIC – should match a field that is both private and static
        // Add a private static field to the test class via reflection (cannot modify source, so we test combination logic)
        // Instead, verify that the combined mask works correctly on existing fields:
        ModifierMaskFilter privateStaticMaskFilter = new ModifierMaskFilter(Modifier.PRIVATE | Modifier.STATIC);
        // No field in TestClass is both private and static, so all should be false
        assertFalse("publicField should not match PRIVATE|STATIC mask", privateStaticMaskFilter.filter(publicFld));
        assertFalse("privateField should not match PRIVATE|STATIC mask (not static)", privateStaticMaskFilter.filter(privateFld));
        assertFalse("staticField should not match PRIVATE|STATIC mask (not private)", privateStaticMaskFilter.filter(staticFld));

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
