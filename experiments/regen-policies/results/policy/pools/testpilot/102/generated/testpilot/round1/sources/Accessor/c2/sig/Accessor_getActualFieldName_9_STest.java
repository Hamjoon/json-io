package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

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
        Accessor accessor = new Accessor() {
            // The abstract methods of Accessor are not needed for this test,
            // so we provide simple stubs.
            @Override public Object get(Object target) { throw new UnsupportedOperationException(); }
            @Override public void set(Object target, Object value) { throw new UnsupportedOperationException(); }
        };

        // --------------------------------------------------------------------
        // 2. Scenario A – No underlying Field, only a logical name.
        // --------------------------------------------------------------------
        // The Accessor class stores its logical name in a private field called "name".
        // We set it via reflection to simulate the state that would be created by the
        // library when an accessor is built from a method (getter/setter) only.
        Field nameField = Accessor.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(accessor, "logicalName");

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
