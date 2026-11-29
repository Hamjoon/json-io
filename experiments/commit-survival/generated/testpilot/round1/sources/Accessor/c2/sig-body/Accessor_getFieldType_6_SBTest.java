package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests the {@link Accessor#getFieldType()} method.
 */
public class Accessor_getFieldType_6_SBTest {

    /** Simple class with fields of different declared types. */
    static class Sample {
        public int intField;
        private String strField;
        protected List<String> listField;
    }

    @Test
    public void testGetFieldType() throws Exception {
        // ----- int primitive field -----
        Field intField = Sample.class.getField("intField"); // public field
        Accessor intAccessor = new Accessor(intField);
        assertEquals("Field type for intField should be int.class", int.class, intAccessor.getFieldType());

        // ----- private String field -----
        Field strField = Sample.class.getDeclaredField("strField"); // private field
        Accessor strAccessor = new Accessor(strField);
        assertEquals("Field type for strField should be String.class", String.class, strAccessor.getFieldType());

        // ----- protected generic List field -----
        Field listField = Sample.class.getDeclaredField("listField"); // protected field
        Accessor listAccessor = new Accessor(listField);
        assertEquals("Field type for listField should be List.class", List.class, listAccessor.getFieldType());
    }
}
