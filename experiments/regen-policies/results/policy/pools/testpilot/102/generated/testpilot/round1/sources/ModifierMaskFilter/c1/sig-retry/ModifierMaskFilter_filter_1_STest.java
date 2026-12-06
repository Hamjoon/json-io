package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.ModifierMaskFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import static org.junit.Assert.*;

public class ModifierMaskFilter_filter_1_STest {

    // Sample class with a variety of field modifiers
    private static class Sample {
        public int pub;
        private int priv;
        static int stat;
        final int fin = 0;
        transient int trans;
        volatile int vol;
    }

    @Test
    public void testFilter() throws Exception {
        // Create a filter that excludes PRIVATE and STATIC fields.
        // The ModifierMaskFilter returns true when a field's modifiers match the mask.
        // Therefore, fields that are PRIVATE or STATIC will cause filter.filter(...) to return true.
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PRIVATE | Modifier.STATIC);

        // Retrieve fields from the Sample class
        Field pubField   = Sample.class.getDeclaredField("pub");
        Field privField  = Sample.class.getDeclaredField("priv");
        Field statField  = Sample.class.getDeclaredField("stat");
        Field finField   = Sample.class.getDeclaredField("fin");
        Field transField = Sample.class.getDeclaredField("trans");
        Field volField   = Sample.class.getDeclaredField("vol");

        // Fields that should be filtered out (i.e., have PRIVATE or STATIC modifiers)
        assertTrue("private field should be filtered (mask matches)", filter.filter(privField));
        assertTrue("static field should be filtered (mask matches)", filter.filter(statField));

        // Fields that should pass the filter (i.e., do NOT have PRIVATE or STATIC modifiers)
        assertFalse("public field should pass (mask does not match)", filter.filter(pubField));
        assertFalse("final field should pass (mask does not match)", filter.filter(finField));
        assertFalse("transient field should pass (mask does not match)", filter.filter(transField));
        assertFalse("volatile field should pass (mask does not match)", filter.filter(volField));

        // Additional sanity check: a filter with no mask never matches any field,
        // so it should return false for every field.
        ModifierMaskFilter acceptAll = new ModifierMaskFilter(0);
        assertFalse("no‑mask filter should not match public field", acceptAll.filter(pubField));
        assertFalse("no‑mask filter should not match private field", acceptAll.filter(privField));
        assertFalse("no‑mask filter should not match static field", acceptAll.filter(statField));
        assertFalse("no‑mask filter should not match final field", acceptAll.filter(finField));
        assertFalse("no‑mask filter should not match transient field", acceptAll.filter(transField));
        assertFalse("no‑mask filter should not match volatile field", acceptAll.filter(volField));
    }
}
