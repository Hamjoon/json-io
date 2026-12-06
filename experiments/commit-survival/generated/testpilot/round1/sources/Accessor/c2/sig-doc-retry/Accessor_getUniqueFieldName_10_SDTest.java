package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Accessor#getUniqueFieldName()}.
 */
public class Accessor_getUniqueFieldName_10_SDTest {

    // Simple class hierarchy where both parent and child declare a field with the same name.
    static class Parent {
        public int duplicate;
    }

    static class Child extends Parent {
        public int duplicate;
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Obtain the two Field objects that share the same simple name.
        Field parentField = Parent.class.getDeclaredField("duplicate");
        Field childField  = Child.class.getDeclaredField("duplicate");

        // Build Accessor instances using the full constructor signature.
        Accessor parentAccessor = new Accessor(
                parentField,
                (MethodHandle) null,
                parentField.getName(),
                parentField.getDeclaringClass().getName(),
                Modifier.isStatic(parentField.getModifiers()),
                Modifier.isFinal(parentField.getModifiers())
        );

        Accessor childAccessor = new Accessor(
                childField,
                (MethodHandle) null,
                childField.getName(),
                childField.getDeclaringClass().getName(),
                Modifier.isStatic(childField.getModifiers()),
                Modifier.isFinal(childField.getModifiers())
        );

        // The child field (the most specific one) should keep the simple name.
        String childUniqueName = childAccessor.getUniqueFieldName();
        // The parent field should be qualified with the short name of its declaring class.
        String parentUniqueName = parentAccessor.getUniqueFieldName();

        assertEquals("duplicate", childUniqueName);
        assertEquals("Parent.duplicate", parentUniqueName);
    }
}
