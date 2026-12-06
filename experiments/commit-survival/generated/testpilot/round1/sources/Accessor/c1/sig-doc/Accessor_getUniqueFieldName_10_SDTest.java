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
    public static class Parent {
        public int duplicate;
    }

    public static class Child extends Parent {
        public int duplicate;
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Obtain the two fields that share the same simple name.
        Field childField   = Child.class.getDeclaredField("duplicate");
        Field parentField  = Parent.class.getDeclaredField("duplicate");

        // Create Accessor instances for each field.
        Accessor childAccessor  = new Accessor(childField);
        Accessor parentAccessor = new Accessor(parentField);

        // The child field (most specific) should keep the plain name.
        String childUniqueName = childAccessor.getUniqueFieldName();
        assertEquals("duplicate", childUniqueName);

        // The parent field should be qualified with its declaring class's short name.
        String parentUniqueName = parentAccessor.getUniqueFieldName();
        assertEquals("Parent.duplicate", parentUniqueName);
    }
}
