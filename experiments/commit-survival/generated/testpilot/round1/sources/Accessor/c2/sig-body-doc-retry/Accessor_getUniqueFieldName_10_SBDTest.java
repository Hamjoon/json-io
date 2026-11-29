package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Accessor_getUniqueFieldName_10_SBDTest {

    // Simple class hierarchy where both parent and child declare a field with the same name.
    static class Parent {
        public int duplicate;
    }

    static class Child extends Parent {
        public int duplicate;
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Obtain the Field objects for the field "duplicate" declared in each class.
        Field parentField = Parent.class.getDeclaredField("duplicate");
        Field childField  = Child.class.getDeclaredField("duplicate");

        // Create Accessor instances from the Field objects.
        Accessor parentAccessor = Accessor.getAccessor(parentField);
        Accessor childAccessor  = Accessor.getAccessor(childField);

        // The child field is the most specific one, so its unique name should be just the field name.
        assertEquals("duplicate", childAccessor.getUniqueFieldName());

        // The parent field collides with the child's field name, therefore it must be qualified
        // with the short (simple) name of its declaring class.
        assertEquals("Parent.duplicate", parentAccessor.getUniqueFieldName());
    }
}
