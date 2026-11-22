package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ModifierMaskFilterTest {

    /**
     * Helper class that defines fields with a variety of Java modifiers.
     */
    private static class Sample {
        public static final int PUBLIC_STATIC_FINAL = 1;
        private int privateField;
        protected volatile long protectedVolatile;
        static String packageStatic;
        transient double transientField;
        volatile boolean volatileField;
        final char finalField = 'c';
    }

    private Field getField(String name) throws NoSuchFieldException {
        return Sample.class.getDeclaredField(name);
    }

    @Test
    public void testPublicModifierDetected() throws Exception {
        Field field = getField("PUBLIC_STATIC_FINAL");
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertTrue("Public field should be accepted when mask includes PUBLIC", filter.filter(field));
    }

    @Test
    public void testPrivateModifierNotDetectedWhenMaskIsPublic() throws Exception {
        Field field = getField("privateField");
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertFalse("Private field should be rejected when mask includes only PUBLIC", filter.filter(field));
    }

    @Test
    public void testMultipleModifiersMask() throws Exception {
        Field protectedVolatile = getField("protectedVolatile");
        // Mask includes both PROTECTED and VOLATILE – the field has both, so result must be true
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PROTECTED | Modifier.VOLATILE);
        assertTrue("Field with PROTECTED and VOLATILE should match combined mask", filter.filter(protectedVolatile));
    }

    @Test
    public void testZeroMaskAlwaysFalse() throws Exception {
        Field anyField = getField("privateField");
        ModifierMaskFilter filter = new ModifierMaskFilter(0);
        assertFalse("Any field should be rejected when mask is zero", filter.filter(anyField));
    }

    @Test
    public void testStaticModifierDetected() throws Exception {
        Field staticField = getField("packageStatic");
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.STATIC);
        assertTrue("Static field should be accepted when mask includes STATIC", filter.filter(staticField));
    }

    @Test
    public void testFinalModifierDetected() throws Exception {
        Field finalField = getField("finalField");
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.FINAL);
        assertTrue("Final field should be accepted when mask includes FINAL", filter.filter(finalField));
    }

    @Test
    public void testTransientModifierDetected() throws Exception {
        Field transientField = getField("transientField");
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.TRANSIENT);
        assertTrue("Transient field should be accepted when mask includes TRANSIENT", filter.filter(transientField));
    }

    @Test
    public void testVolatileModifierDetected() throws Exception {
        Field volatileField = getField("volatileField");
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.VOLATILE);
        assertTrue("Volatile field should be accepted when mask includes VOLATILE", filter.filter(volatileField));
    }

    @Test
    public void testMaskWithIrrelevantBitsDoesNotAffectResult() throws Exception {
        Field field = getField("privateField");
        // Use a mask that has bits set which are not part of any Java modifier (e.g., 0x8000)
        int irrelevantMask = Modifier.PRIVATE | 0x8000;
        ModifierMaskFilter filter = new ModifierMaskFilter(irrelevantMask);
        assertTrue("Private field should be accepted even if mask contains irrelevant bits", filter.filter(field));
    }
}
