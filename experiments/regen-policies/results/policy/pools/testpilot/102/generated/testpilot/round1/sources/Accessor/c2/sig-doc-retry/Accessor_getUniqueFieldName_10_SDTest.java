package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.invoke.MethodHandle;

/**
 * Tests for {@link Accessor#getUniqueFieldName()}.
 */
public class Accessor_getUniqueFieldName_10_SDTest {

    // Simple inheritance hierarchy where both classes declare a field with the same name.
    static class Parent {
        public int duplicate;
    }

    static class Child extends Parent {
        public int duplicate;
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Obtain the two fields that share the same simple name.
        Field parentField = Parent.class.getDeclaredField("duplicate");
        Field childField  = Child.class.getDeclaredField("duplicate");

        // Create Accessor instances for each field.
        // The Accessor constructor requires additional parameters; we provide sensible defaults:
        //   - MethodHandle: null (not needed for this test)
        //   - Declaring class name: simple name of the class that declares the field
        //   - Field name: the simple field name
        //   - isStatic: false (the fields are instance fields)
        //   - isFinal: false (the fields are not final)
        Accessor parentAccessor = new Accessor(
                parentField,
                null,
                parentField.getDeclaringClass().getSimpleName(),
                parentField.getName(),
                false,
                false);

        Accessor childAccessor = new Accessor(
                childField,
                null,
                childField.getDeclaringClass().getSimpleName(),
                childField.getName(),
                false,
                false);

        // The child field (most specific) should keep the simple name.
        assertEquals("duplicate", childAccessor.getUniqueFieldName());

        // The parent field should be qualified with the short name of its declaring class.
        assertEquals("Parent.duplicate", parentAccessor.getUniqueFieldName());
    }
}
