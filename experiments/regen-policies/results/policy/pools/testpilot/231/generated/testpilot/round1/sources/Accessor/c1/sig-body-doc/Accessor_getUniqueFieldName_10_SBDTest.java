package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#getUniqueFieldName()}.
 */
public class Accessor_getUniqueFieldName_10_SBDTest {

    // Simple class hierarchy where both parent and child declare a field with the same name.
    static class Parent {
        public int value;
    }

    static class Child extends Parent {
        public int value;
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Obtain the two fields that share the same name.
        Field childField = Child.class.getDeclaredField("value");
        Field parentField = Parent.class.getDeclaredField("value");

        // Create Accessor instances for each field.
        Accessor childAccessor = new Accessor(childField);
        Accessor parentAccessor = new Accessor(parentField);

        // The child field (the most derived) should keep the plain name.
        String childUniqueName = childAccessor.getUniqueFieldName();
        assertEquals("value", childUniqueName);

        // The parent field should be qualified with the short name of its declaring class.
        String parentUniqueName = parentAccessor.getUniqueFieldName();
        assertEquals("Parent.value", parentUniqueName);
    }
}
