package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import java.lang.reflect.Field;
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

        // Create Accessor instances for each field. The constructor that accepts a Field is
        // package‑private, but this test resides in the same package, so it is accessible.
        Accessor childAccessor  = new Accessor(childField);
        Accessor parentAccessor = new Accessor(parentField);

        // The child field (the most derived) should keep the simple name.
        String childUniqueName = childAccessor.getUniqueFieldName();
        // The parent field should be qualified with the short (simple) name of its declaring class.
        String parentUniqueName = parentAccessor.getUniqueFieldName();

        assertEquals("value", childUniqueName);
        assertEquals("Parent.value", parentUniqueName);
    }
}
