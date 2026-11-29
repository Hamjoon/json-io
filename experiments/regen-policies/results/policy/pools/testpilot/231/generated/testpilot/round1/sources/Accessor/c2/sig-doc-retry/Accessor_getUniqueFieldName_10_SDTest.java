package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Accessor#getUniqueFieldName()}.
 *
 * The contract states that when two fields share the same name in a class hierarchy,
 * the field declared in the more parent class is qualified with the short name of its
 * declaring class, while the field declared in the child class retains the simple name.
 */
public class Accessor_getUniqueFieldName_10_SDTest {

    // Simple hierarchy with a duplicate field name.
    static class Parent {
        public int duplicate;
    }

    static class Child extends Parent {
        public int duplicate;
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Obtain the two fields that share the same name.
        Field parentField = Parent.class.getDeclaredField("duplicate");
        Field childField  = Child.class.getDeclaredField("duplicate");

        // The Accessor constructor in the current library version requires additional
        // parameters (MethodHandle getter, MethodHandle setter, String name,
        // String type, boolean isStatic, boolean isFinal).  For the purpose of this
        // test only the field reference is needed, so we safely pass null/false for the
        // remaining arguments.
        Accessor parentAccessor = new Accessor(parentField,
                                               (MethodHandle) null,
                                               (MethodHandle) null,
                                               null,
                                               null,
                                               false,
                                               false);
        Accessor childAccessor  = new Accessor(childField,
                                               (MethodHandle) null,
                                               (MethodHandle) null,
                                               null,
                                               null,
                                               false,
                                               false);

        // The child field should keep the simple name.
        assertEquals("duplicate", childAccessor.getUniqueFieldName());

        // The parent field should be qualified with the short name of its declaring class.
        // According to the specification, the format is "Parent.duplicate".
        assertEquals("Parent.duplicate", parentAccessor.getUniqueFieldName());
    }
}
