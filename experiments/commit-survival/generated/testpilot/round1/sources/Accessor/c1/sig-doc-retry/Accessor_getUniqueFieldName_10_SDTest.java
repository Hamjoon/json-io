package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Accessor#getUniqueFieldName()}.
 */
public class Accessor_getUniqueFieldName_10_SDTest {

    // Simple class hierarchy where both parent and child declare a field with the same name.
    public static class Parent {
        public int duplicate;
    }

    public static class Child extends Parent {
        public int duplicate;
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Obtain the two fields that share the same simple name.
        Field childField  = Child.class.getDeclaredField("duplicate");
        Field parentField = Parent.class.getDeclaredField("duplicate");

        // The Accessor constructor in the current version requires additional parameters.
        // We can safely pass null/false for the parameters that are not needed for this test.
        Accessor childAccessor = new Accessor(
                childField,
                (MethodHandle) null,   // getter handle
                null,                  // getter name
                null,                  // setter name
                false,                 // isGetter
                false                  // isSetter
        );

        Accessor parentAccessor = new Accessor(
                parentField,
                (MethodHandle) null,
                null,
                null,
                false,
                false
        );

        // The child field (most specific) should keep the plain name.
        String childUniqueName = childAccessor.getUniqueFieldName();
        assertEquals("duplicate", childUniqueName);

        // The parent field should be qualified with its declaring class's short name.
        String parentUniqueName = parentAccessor.getUniqueFieldName();
        assertEquals("Parent.duplicate", parentUniqueName);
    }
}
