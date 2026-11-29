package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.ModifierMaskFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public class ModifierMaskFilter_filter_1_SBTest {

    // Helper class containing fields with known modifiers
    private static class Sample {
        public int publicField;
        private int privateField;
        protected static int protectedStaticField;
        static final int staticFinalField = 0;
    }

    @Test
    public void testFilter() throws Exception {
        // Create a filter that matches PUBLIC modifiers
        ModifierMaskFilter publicFilter = new ModifierMaskFilter(Modifier.PUBLIC);
        // Create a filter that matches STATIC modifiers
        ModifierMaskFilter staticFilter = new ModifierMaskFilter(Modifier.STATIC);
        // Create a filter that matches PRIVATE modifiers
        ModifierMaskFilter privateFilter = new ModifierMaskFilter(Modifier.PRIVATE);
        // Create a filter that matches PROTECTED modifiers
        ModifierMaskFilter protectedFilter = new ModifierMaskFilter(Modifier.PROTECTED);
        // Create a filter that matches FINAL modifiers
        ModifierMaskFilter finalFilter = new ModifierMaskFilter(Modifier.FINAL);

        // Retrieve the fields via reflection
        Field publicField = Sample.class.getDeclaredField("publicField");
        Field privateField = Sample.class.getDeclaredField("privateField");
        Field protectedStaticField = Sample.class.getDeclaredField("protectedStaticField");
        Field staticFinalField = Sample.class.getDeclaredField("staticFinalField");

        // Verify PUBLIC mask
        assertTrue("publicField should be accepted by PUBLIC mask", publicFilter.filter(publicField));
        assertFalse("privateField should be rejected by PUBLIC mask", publicFilter.filter(privateField));

        // Verify STATIC mask
        assertTrue("protectedStaticField should be accepted by STATIC mask", staticFilter.filter(protectedStaticField));
        assertTrue("staticFinalField should be accepted by STATIC mask", staticFilter.filter(staticFinalField));
        assertFalse("publicField should be rejected by STATIC mask", staticFilter.filter(publicField));

        // Verify PRIVATE mask
        assertTrue("privateField should be accepted by PRIVATE mask", privateFilter.filter(privateField));
        assertFalse("publicField should be rejected by PRIVATE mask", privateFilter.filter(publicField));

        // Verify PROTECTED mask
        assertTrue("protectedStaticField should be accepted by PROTECTED mask", protectedFilter.filter(protectedStaticField));
        assertFalse("publicField should be rejected by PROTECTED mask", protectedFilter.filter(publicField));

        // Verify FINAL mask (staticFinalField is both STATIC and FINAL)
        assertTrue("staticFinalField should be accepted by FINAL mask", finalFilter.filter(staticFinalField));
        assertFalse("publicField should be rejected by FINAL mask", finalFilter.filter(publicField));
    }
}
