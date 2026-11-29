package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.ModifierMaskFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import static org.junit.Assert.*;

public class ModifierMaskFilter_filter_1_SBTest {

    @Test
    public void testFilter() throws Exception {
        // Sample class with fields of different modifiers
        class Sample {
            public int pub;
            private int pri;
            protected int prot;
            static int stat;
        }

        // Filter that matches only PUBLIC fields
        ModifierMaskFilter publicFilter = new ModifierMaskFilter(Modifier.PUBLIC);
        Field pubField = Sample.class.getDeclaredField("pub");
        Field priField = Sample.class.getDeclaredField("pri");
        Field protField = Sample.class.getDeclaredField("prot");
        Field statField = Sample.class.getDeclaredField("stat");

        // PUBLIC field should pass, others should fail
        assertTrue("public field should be accepted", publicFilter.filter(pubField));
        assertFalse("private field should be rejected", publicFilter.filter(priField));
        assertFalse("protected field should be rejected", publicFilter.filter(protField));
        assertFalse("static field (no PUBLIC modifier) should be rejected", publicFilter.filter(statField));

        // Filter that matches PRIVATE or PROTECTED fields
        ModifierMaskFilter privateOrProtectedFilter = new ModifierMaskFilter(Modifier.PRIVATE | Modifier.PROTECTED);
        assertTrue("private field should be accepted", privateOrProtectedFilter.filter(priField));
        assertTrue("protected field should be accepted", privateOrProtectedFilter.filter(protField));
        assertFalse("public field should be rejected", privateOrProtectedFilter.filter(pubField));
        assertFalse("static field should be rejected", privateOrProtectedFilter.filter(statField));
    }
}
