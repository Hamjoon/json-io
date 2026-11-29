package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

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

        // Create Accessor instances for each field.
        Accessor parentAccessor = new Accessor(parentField);
        Accessor childAccessor  = new Accessor(childField);

        // The child field (the most specific one) should keep the simple name.
        String childUniqueName = childAccessor.getUniqueFieldName();
        // The parent field should be qualified with the short name of its declaring class.
        String parentUniqueName = parentAccessor.getUniqueFieldName();

        assertEquals("duplicate", childUniqueName);
        assertEquals("Parent.duplicate", parentUniqueName);
    }
}
