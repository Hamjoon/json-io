package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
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
    public void testGetUniqueFieldName() {
        // Obtain Accessor instances for the field "duplicate" declared in each class.
        Accessor parentAccessor = Accessor.getAccessor(Parent.class, "duplicate");
        Accessor childAccessor  = Accessor.getAccessor(Child.class,  "duplicate");

        // The child field is the most specific one, so its unique name should be just the field name.
        assertEquals("duplicate", childAccessor.getUniqueFieldName());

        // The parent field collides with the child's field name, therefore it must be qualified
        // with the short (simple) name of its declaring class.
        assertEquals("Parent.duplicate", parentAccessor.getUniqueFieldName());
    }
}
