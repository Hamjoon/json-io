package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.invoke.MethodHandle;
import java.util.List;

/**
 * Tests for {@link Accessor#getFieldType()}.
 */
public class Accessor_getFieldType_6_SBTest {

    // Simple class with fields of different types for reflection.
    private static class Sample {
        int intField;
        String stringField;
        List<String> listField;
    }

    /**
     * Helper method to create an {@link Accessor} instance for a given {@link Field}.
     * The {@link Accessor} constructor requires several additional parameters that are
     * not relevant for the {@code getFieldType()} test, so we pass default values.
     *
     * @param field the field to wrap
     * @return a new {@link Accessor} instance
     */
    private static Accessor createAccessor(Field field) {
        // The Accessor constructor signature is:
        // Accessor(Field field,
        //          MethodHandle methodHandle,
        //          String name,
        //          String declaringClassName,
        //          boolean isGetter,
        //          boolean isSetter)
        // For the purpose of this test we can safely pass null/false for the
        // additional arguments because they are not used by getFieldType().
        return new Accessor(field, null, null, null, false, false);
    }

    @Test
    public void testGetFieldType() throws Exception {
        // int field
        Field intFld = Sample.class.getDeclaredField("intField");
        Accessor intAccessor = createAccessor(intFld);
        assertEquals("Field type for intField should be int", int.class, intAccessor.getFieldType());

        // String field
        Field strFld = Sample.class.getDeclaredField("stringField");
        Accessor strAccessor = createAccessor(strFld);
        assertEquals("Field type for stringField should be String", String.class, strAccessor.getFieldType());

        // List field (type erasure -> java.util.List)
        Field listFld = Sample.class.getDeclaredField("listField");
        Accessor listAccessor = createAccessor(listFld);
        assertEquals("Field type for listField should be List", List.class, listAccessor.getFieldType());
    }
}
