package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.ModifierMaskFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import static org.junit.Assert.*;

public class ModifierMaskFilter_filter_1_SBTest {

    // Helper class containing fields with various modifiers
    private static class TestClass {
        public int publicField;
        private int privateField;
        protected static int protectedStaticField;
        static final int staticFinalField = 0;
        private static int privateStaticField;
    }

    @Test
    public void testFilter() throws Exception {
        // ----- Test PUBLIC mask -----
        ModifierMaskFilter publicMaskFilter = new ModifierMaskFilter(Modifier.PUBLIC);
        Field publicFld = TestClass.class.getDeclaredField("publicField");
        Field privateFld = TestClass.class.getDeclaredField("privateField");
        assertTrue("public field should pass PUBLIC mask", publicMaskFilter.filter(publicFld));
        assertFalse("private field should not pass PUBLIC mask", publicMaskFilter.filter(privateFld));

        // ----- Test PRIVATE mask -----
        ModifierMaskFilter privateMaskFilter = new ModifierMaskFilter(Modifier.PRIVATE);
        assertTrue("private field should pass PRIVATE mask", privateMaskFilter.filter(privateFld));
        assertFalse("public field should not pass PRIVATE mask", privateMaskFilter.filter(publicFld));

        // ----- Test STATIC mask (any static field) -----
        ModifierMaskFilter staticMaskFilter = new ModifierMaskFilter(Modifier.STATIC);
        Field protectedStaticFld = TestClass.class.getDeclaredField("protectedStaticField");
        Field privateStaticFld = TestClass.class.getDeclaredField("privateStaticField");
        Field staticFinalFld = TestClass.class.getDeclaredField("staticFinalField");
        assertTrue("protected static field should pass STATIC mask", staticMaskFilter.filter(protectedStaticFld));
        assertTrue("private static field should pass STATIC mask", staticMaskFilter.filter(privateStaticFld));
        assertTrue("static final field should pass STATIC mask", staticMaskFilter.filter(staticFinalFld));

        // ----- Test combination mask (PRIVATE | STATIC) -----
        // The current implementation of ModifierMaskFilter returns true if *any* of the bits in the mask match.
        // Therefore a field that is either PRIVATE or STATIC (or both) should pass.
        ModifierMaskFilter privateStaticMaskFilter = new ModifierMaskFilter(Modifier.PRIVATE | Modifier.STATIC);
        assertTrue("private static field should pass PRIVATE|STATIC mask", privateStaticMaskFilter.filter(privateStaticFld));
        assertTrue("protected static field should also pass PRIVATE|STATIC mask (matches STATIC)", privateStaticMaskFilter.filter(protectedStaticFld));
        assertTrue("private field (non‑static) should also pass PRIVATE|STATIC mask (matches PRIVATE)", privateStaticMaskFilter.filter(privateFld));
        assertFalse("public field should not pass PRIVATE|STATIC mask", privateStaticMaskFilter.filter(publicFld));
    }
}
