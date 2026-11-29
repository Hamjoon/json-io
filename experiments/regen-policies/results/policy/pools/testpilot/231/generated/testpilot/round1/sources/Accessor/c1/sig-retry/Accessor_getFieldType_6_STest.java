package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Unit test for {@link Accessor#getFieldType()}.
 *
 * The original test tried to instantiate {@code Accessor} via a
 * package‑private constructor that does not exist in the current
 * version of json‑io.  The library provides a static factory method
 * {@code Accessor.get(Field)} (package‑private in older releases).  To
 * keep the test robust across versions we obtain the method via
 * reflection and invoke it.
 */
public class Accessor_getFieldType_6_STest {

    /** Simple class with fields of various declared types. */
    private static class Sample {
        private int intField;
        private String stringField;
        private List<String> listField;
    }

    @Test
    public void testGetFieldType() throws Exception {
        // Retrieve the three fields via reflection.
        Field intFld  = Sample.class.getDeclaredField("intField");
        Field strFld  = Sample.class.getDeclaredField("stringField");
        Field listFld = Sample.class.getDeclaredField("listField");

        // The Accessor class supplies a static factory method `get(Field)`.
        // It may be package‑private, so we locate it reflectively.
        Method getAccessor = Accessor.class.getDeclaredMethod("get", Field.class);
        getAccessor.setAccessible(true);

        // Create Accessor instances for each field.
        Accessor intAccessor  = (Accessor) getAccessor.invoke(null, intFld);
        Accessor strAccessor  = (Accessor) getAccessor.invoke(null, strFld);
        Accessor listAccessor = (Accessor) getAccessor.invoke(null, listFld);

        // Verify that getFieldType() returns the exact declared type of each field.
        assertEquals("int field type should be primitive int", int.class, intAccessor.getFieldType());
        assertEquals("String field type should be java.lang.String", String.class, strAccessor.getFieldType());
        assertEquals("List field type should be java.util.List", List.class, listAccessor.getFieldType());
    }
}
