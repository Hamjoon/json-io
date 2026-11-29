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
        // Create a filter that excludes PRIVATE and STATIC fields
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PRIVATE | Modifier.STATIC);

        // Retrieve fields from the Sample class
        Field pubField   = Sample.class.getDeclaredField("pub");
        Field privField  = Sample.class.getDeclaredField("priv");
        Field statField  = Sample.class.getDeclaredField("stat");
        Field finField   = Sample.class.getDeclaredField("fin");
        Field transField = Sample.class.getDeclaredField("trans");
        Field volField   = Sample.class.getDeclaredField("vol");

        // Fields that should pass the filter (i.e., not have PRIVATE or STATIC modifiers)
        assertTrue("public field should be accepted", filter.filter(pubField));
        assertTrue("final field should be accepted", filter.filter(finField));
        assertTrue("transient field should be accepted", filter.filter(transField));
        assertTrue("volatile field should be accepted", filter.filter(volField));

        // Fields that should be filtered out (i.e., have PRIVATE or STATIC modifiers)
        assertFalse("private field should be rejected", filter.filter(privField));
        assertFalse("static field should be rejected", filter.filter(statField));

        // Additional sanity check: a filter with no mask accepts every field
        ModifierMaskFilter acceptAll = new ModifierMaskFilter(0);
        assertTrue(acceptAll.filter(pubField));
        assertTrue(acceptAll.filter(privField));
        assertTrue(acceptAll.filter(statField));
        assertTrue(acceptAll.filter(finField));
        assertTrue(acceptAll.filter(transField));
        assertTrue(acceptAll.filter(volField));
    }
}
