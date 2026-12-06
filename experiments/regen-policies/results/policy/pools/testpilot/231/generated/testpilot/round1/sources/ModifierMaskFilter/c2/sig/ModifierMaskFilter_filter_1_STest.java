package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.ModifierMaskFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import static org.junit.Assert.*;

public class ModifierMaskFilter_filter_1_STest {

    @Test
    public void testFilter() throws Exception {
        // Exclude static and transient fields
        int mask = Modifier.STATIC | Modifier.TRANSIENT;
        ModifierMaskFilter filter = new ModifierMaskFilter(mask);

        Field publicField = TestClass.class.getDeclaredField("publicField");
        Field staticField = TestClass.class.getDeclaredField("staticField");
        Field transientField = TestClass.class.getDeclaredField("transientField");
        Field privateFinalField = TestClass.class.getDeclaredField("privateFinalField");

        // Fields that are NOT matched by the mask should pass the filter (return true)
        assertTrue("publicField should be accepted", filter.filter(publicField));
        assertTrue("privateFinalField should be accepted", filter.filter(privateFinalField));

        // Fields whose modifiers intersect the mask should be filtered out (return false)
        assertFalse("staticField should be rejected", filter.filter(staticField));
        assertFalse("transientField should be rejected", filter.filter(transientField));
    }

    // Helper class containing fields with various modifiers
    private static class TestClass {
        public int publicField;
        public static int staticField;
        public transient int transientField;
        private final int privateFinalField = 0;
    }
}
