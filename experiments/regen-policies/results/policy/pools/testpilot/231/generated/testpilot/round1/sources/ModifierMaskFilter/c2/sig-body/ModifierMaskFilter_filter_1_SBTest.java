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
        static int staticField;
        final int finalField = 0;
    }

    @Test
    public void testFilter() throws Exception {
        // Mask that matches PUBLIC modifier
        ModifierMaskFilter publicMaskFilter = new ModifierMaskFilter(Modifier.PUBLIC);
        Field publicField = TestClass.class.getDeclaredField("publicField");
        Field privateField = TestClass.class.getDeclaredField("privateField");

        // publicField has PUBLIC modifier → should be true
        assertTrue("Public field should match PUBLIC mask", publicMaskFilter.filter(publicField));
        // privateField does not have PUBLIC modifier → should be false
        assertFalse("Private field should not match PUBLIC mask", publicMaskFilter.filter(privateField));

        // Mask that matches STATIC modifier
        ModifierMaskFilter staticMaskFilter = new ModifierMaskFilter(Modifier.STATIC);
        Field staticField = TestClass.class.getDeclaredField("staticField");

        // staticField has STATIC modifier → should be true
        assertTrue("Static field should match STATIC mask", staticMaskFilter.filter(staticField));
        // publicField does not have STATIC modifier → should be false
        assertFalse("Public field should not match STATIC mask", staticMaskFilter.filter(publicField));
    }
}
