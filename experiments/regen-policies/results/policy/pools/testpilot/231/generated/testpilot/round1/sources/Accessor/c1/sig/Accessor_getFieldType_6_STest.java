package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Constructor;
import java.util.List;

public class Accessor_getFieldType_6_STest {

    // Sample class with fields of different types to exercise Accessor#getFieldType()
    private static class Sample {
        private int intField;
        private String stringField;
        private List<String> listField;
    }

    @Test
    public void testGetFieldType() throws Exception {
        // Obtain the three fields via reflection
        Field intFld = Sample.class.getDeclaredField("intField");
        Field strFld = Sample.class.getDeclaredField("stringField");
        Field listFld = Sample.class.getDeclaredField("listField");

        // Accessor does not expose a public constructor in the library, so use reflection to
        // locate the (likely) package‑private constructor that accepts a java.lang.reflect.Field.
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class);
        ctor.setAccessible(true);

        // Create Accessor instances for each field
        Accessor intAccessor = ctor.newInstance(intFld);
        Accessor strAccessor = ctor.newInstance(strFld);
        Accessor listAccessor = ctor.newInstance(listFld);

        // Verify that getFieldType() returns the exact declared type of each field
        assertEquals("int field type should be primitive int", int.class, intAccessor.getFieldType());
        assertEquals("String field type should be java.lang.String", String.class, strAccessor.getFieldType());
        assertEquals("List field type should be java.util.List", List.class, listAccessor.getFieldType());
    }
}
