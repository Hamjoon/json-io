package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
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
        // Obtain the two fields that share the same simple name.
        Field parentField = Parent.class.getDeclaredField("duplicate");
        Field childField  = Child.class.getDeclaredField("duplicate");

        // The Accessor constructor (as of json‑io 4.x) expects:
        //   Field field,
        //   MethodHandle methodHandle,
        //   String getterName,
        //   String setterName,
        //   boolean isPublic,
        //   boolean isStatic
        // For a plain public instance field we can pass null for the MethodHandle and
        // the accessor method names, and set the flags accordingly.
        Accessor parentAccessor = new Accessor(parentField,
                                               (MethodHandle) null,
                                               null,
                                               null,
                                               true,   // isPublic
                                               false); // isStatic

        Accessor childAccessor = new Accessor(childField,
                                              (MethodHandle) null,
                                              null,
                                              null,
                                              true,   // isPublic
                                              false); // isStatic

        // The child field should keep the simple name because it is the most specific declaration.
        String childUnique = childAccessor.getUniqueFieldName();
        assertEquals("duplicate", childUnique);

        // The parent field must be qualified with the short name of its declaring class.
        String parentUnique = parentAccessor.getUniqueFieldName();
        String expectedParentUnique = Parent.class.getSimpleName() + ".duplicate";
        assertEquals(expectedParentUnique, parentUnique);

        // Sanity check: the two unique names are different.
        assertNotEquals(childUnique, parentUnique);
    }
}
