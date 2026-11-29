package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class Accessor_getUniqueFieldName_10_SDTest {

    // Simple class hierarchy where both parent and child declare a field with the same name.
    static class Parent {
        public int value;
    }

    static class Child extends Parent {
        public int value;
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Obtain the two fields that share the same simple name.
        Field parentField = Parent.class.getDeclaredField("value");
        Field childField  = Child.class.getDeclaredField("value");

        // Build Accessor instances using the public constructor that matches the current API.
        // The constructor requires a MethodHandle, the field name, the field type name,
        // and flags indicating whether the field is static or final.
        Accessor childAccessor = new Accessor(
                childField,
                (MethodHandle) null,
                childField.getName(),
                childField.getType().getName(),
                Modifier.isStatic(childField.getModifiers()),
                Modifier.isFinal(childField.getModifiers())
        );

        Accessor parentAccessor = new Accessor(
                parentField,
                (MethodHandle) null,
                parentField.getName(),
                parentField.getType().getName(),
                Modifier.isStatic(parentField.getModifiers()),
                Modifier.isFinal(parentField.getModifiers())
        );

        // The child field (the most derived) should keep the simple name.
        String childUniqueName = childAccessor.getUniqueFieldName();
        // The parent field should be qualified with the short (simple) name of its declaring class.
        String parentUniqueName = parentAccessor.getUniqueFieldName();

        assertEquals("value", childUniqueName);
        assertEquals("Parent.value", parentUniqueName);
    }
}
