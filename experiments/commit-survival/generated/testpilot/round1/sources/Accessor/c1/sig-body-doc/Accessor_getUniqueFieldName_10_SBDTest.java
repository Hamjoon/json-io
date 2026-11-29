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
        // Obtain the two fields that share the same simple name.
        Field parentField = Parent.class.getDeclaredField("duplicate");
        Field childField  = Child.class.getDeclaredField("duplicate");

        // The Accessor constructor used by json‑io (version 4.x) takes the field and a series of
        // boolean flags describing the accessor characteristics.  For this test we only need
        // a non‑static, public field, so the flags are set accordingly.
        Accessor parentAccessor = new Accessor(parentField,
                                                false, // isGetter
                                                false, // isSetter
                                                true,  // isPublic
                                                false, // isStatic
                                                false, // isTransient
                                                false, // isFinal
                                                false, // isEnumConstant
                                                false  // isSynthetic
        );

        Accessor childAccessor = new Accessor(childField,
                                               false,
                                               false,
                                               true,
                                               false,
                                               false,
                                               false,
                                               false,
                                               false
        );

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
