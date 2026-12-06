package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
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

    @Test
    public void testGetFieldType() throws Exception {
        // int field
        Field intFld = Sample.class.getDeclaredField("intField");
        Accessor intAccessor = new Accessor(intFld);
        assertEquals("Field type for intField should be int", int.class, intAccessor.getFieldType());

        // String field
        Field strFld = Sample.class.getDeclaredField("stringField");
        Accessor strAccessor = new Accessor(strFld);
        assertEquals("Field type for stringField should be String", String.class, strAccessor.getFieldType());

        // List field (type erasure -> java.util.List)
        Field listFld = Sample.class.getDeclaredField("listField");
        Accessor listAccessor = new Accessor(listFld);
        assertEquals("Field type for listField should be List", List.class, listAccessor.getFieldType());
    }
}
