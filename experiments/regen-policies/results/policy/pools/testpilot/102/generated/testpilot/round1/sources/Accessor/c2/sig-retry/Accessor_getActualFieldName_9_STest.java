package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;

/**
 * Tests the {@link Accessor#getActualFieldName()} method.
 */
public class Accessor_getActualFieldName_9_STest {

    /**
     * Verifies that {@code getActualFieldName()} returns the name of the underlying {@link Field}
     * when one is present, otherwise it falls back to the logical accessor name.
     */
    @Test
    public void testGetActualFieldName() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a minimal concrete Accessor implementation.
        // --------------------------------------------------------------------
        // The constructor of Accessor requires a Field, a MethodHandle, the logical
        // name, the type name, and two boolean flags.  For this test we only care
        // about the logical name, so the other arguments can be null / false.
        Accessor accessor = new Accessor(null, (MethodHandle) null,
                "logicalName", null, false, false) {
            @Override public Object get(Object target) { return null; }
            @Override public void set(Object target, Object value) { }
        };

        // --------------------------------------------------------------------
        // 2. Scenario A – No underlying Field, only a logical name.
        // --------------------------------------------------------------------
        // With no Field attached, getActualFieldName() should return the logical name.
        assertEquals("logicalName", accessor.getActualFieldName());

        // --------------------------------------------------------------------
        // 3. Scenario B – An underlying java.lang.reflect.Field is present.
        // --------------------------------------------------------------------
        // Define a simple class with a public field to obtain a real Field instance.
        class Sample {
            public int realField;
        }
        Field realField = Sample.class.getDeclaredField("realField");

        // The Accessor class holds the reflective Field in a private field called "field".
        Field fieldField = Accessor.class.getDeclaredField("field");
        fieldField.setAccessible(true);
        fieldField.set(accessor, realField);

        // Now getActualFieldName() must return the name of the real field.
        assertEquals("realField", accessor.getActualFieldName());
    }
}
