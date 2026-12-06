package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.lang.invoke.MethodHandle;

/**
 * Tests the {@link Accessor#getUniqueFieldName()} method.
 *
 * The expectation is that when two fields with the same simple name exist in a class hierarchy,
 * the field declared in the parent class will have its unique name qualified with the short name
 * of the declaring class, while the field declared in the child class will retain the simple name.
 */
public class Accessor_getUniqueFieldName_10_SBDTest {

    // Simple class hierarchy with duplicate field names.
    static class Parent {
        public int dup;
    }

    static class Child extends Parent {
        public int dup;
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Obtain the two fields that share the same simple name.
        Field parentField = Parent.class.getDeclaredField("dup");
        Field childField  = Child.class .getDeclaredField("dup");

        // Create Accessor instances for each field.
        // The Accessor constructor requires a MethodHandle and a few additional parameters.
        // For the purpose of this test we can safely pass null/false values because
        // getUniqueFieldName() only depends on the Field itself.
        Accessor parentAccessor = new Accessor(parentField, null, null, null, false, false);
        Accessor childAccessor  = new Accessor(childField , null, null, null, false, false);

        // Retrieve the unique field names.
        String parentUnique = parentAccessor.getUniqueFieldName();
        String childUnique  = childAccessor .getUniqueFieldName();

        // The child field should keep the simple name.
        assertEquals("dup", childUnique);

        // The parent field should be qualified with the short name of its declaring class.
        // The exact format used by Accessor is not part of the public contract, but it must
        // contain the declaring class name ("Parent") and the original field name.
        assertThat(parentUnique, allOf(
                containsString("Parent"),
                containsString("dup")
        ));

        // The two unique names must be different.
        assertNotEquals(parentUnique, childUnique);
    }
}
