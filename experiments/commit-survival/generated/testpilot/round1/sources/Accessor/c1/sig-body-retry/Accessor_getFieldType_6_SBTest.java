package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class Accessor_getFieldType_6_SBTest {

    // Simple class with fields of different types for testing
    private static class Sample {
        private int intField;
        private String strField;
        private List<String> listField;
    }

    @Test
    public void testGetFieldType() throws Exception {
        // int field
        Field intFld = Sample.class.getDeclaredField("intField");
        Accessor intAccessor = new Accessor(intFld, (MethodHandle) null, null, null, false, false);
        assertEquals(int.class, intAccessor.getFieldType());

        // String field
        Field strFld = Sample.class.getDeclaredField("strField");
        Accessor strAccessor = new Accessor(strFld, (MethodHandle) null, null, null, false, false);
        assertEquals(String.class, strAccessor.getFieldType());

        // List field (type erasure -> List.class)
        Field listFld = Sample.class.getDeclaredField("listField");
        Accessor listAccessor = new Accessor(listFld, (MethodHandle) null, null, null, false, false);
        assertEquals(List.class, listAccessor.getFieldType());
    }
}
