package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#getUniqueFieldName()}.
 */
public class Accessor_getUniqueFieldName_10_SDTest {

    // Simple class hierarchy where both parent and child declare a field with the same name.
    static class Parent {
        // The field that will be hidden by the child class.
        public int duplicate;
    }

    static class Child extends Parent {
        // Hides the field declared in Parent.
        public int duplicate;
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Obtain the Field objects for both the parent and child declarations.
        Field parentField = Parent.class.getDeclaredField("duplicate");
        Field childField  = Child.class.getDeclaredField("duplicate");

        // Create Accessor instances for each field.  The Accessor constructor requires
        // additional parameters (MethodHandle, getter name, setter name, and flags).
        // For the purpose of this test we can safely pass null/empty values because
        // getUniqueFieldName() only depends on the Field itself.
        Accessor parentAccessor = new Accessor(parentField,
                                               (MethodHandle) null,
                                               null,
                                               null,
                                               false,
                                               false);
        Accessor childAccessor  = new Accessor(childField,
                                               (MethodHandle) null,
                                               null,
                                               null,
                                               false,
                                               false);

        // The child field is the most specific declaration, so its unique name should be just the field name.
        assertEquals("duplicate", childAccessor.getUniqueFieldName());

        // The parent field is hidden by the child, therefore its unique name must be qualified
        // with the short name of the declaring class.
        assertEquals("Parent.duplicate", parentAccessor.getUniqueFieldName());

        // As a sanity check, a field that is not duplicated should also return its simple name.
        class Solo {
            public String alone;
        }
        Field soloField = Solo.class.getDeclaredField("alone");
        Accessor soloAccessor = new Accessor(soloField,
                                             (MethodHandle) null,
                                             null,
                                             null,
                                             false,
                                             false);
        assertEquals("alone", soloAccessor.getUniqueFieldName());
    }
}
