package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link Accessor#getFieldType()}.
 */
public class Accessor_getFieldType_6_STest {

    // Sample class with fields of different types to be used by the test.
    private static class Sample {
        int intField;
        String stringField;
        List<String> listField;
    }

    @Test
    public void testGetFieldType() throws Exception {
        // ----- int field -----
        Field intFld = Sample.class.getDeclaredField("intField");
        Accessor intAccessor = Accessor.getAccessor(intFld);
        assertEquals("Field type for intField should be int.class", int.class, intAccessor.getFieldType());

        // ----- String field -----
        Field strFld = Sample.class.getDeclaredField("stringField");
        Accessor strAccessor = Accessor.getAccessor(strFld);
        assertEquals("Field type for stringField should be String.class", String.class, strAccessor.getFieldType());

        // ----- List field (raw type) -----
        Field listFld = Sample.class.getDeclaredField("listField");
        Accessor listAccessor = Accessor.getAccessor(listFld);
        // The generic type information is erased at runtime, so the raw type is java.util.List
        assertEquals("Field type for listField should be List.class (raw type)", List.class, listAccessor.getFieldType());
    }
}
