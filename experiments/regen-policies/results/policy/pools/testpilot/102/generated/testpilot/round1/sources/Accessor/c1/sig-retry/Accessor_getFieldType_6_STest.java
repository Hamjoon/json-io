package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Accessor_getFieldType_6_STest {

    /** Simple POJO used for reflection‑based tests. */
    private static class Sample {
        private int intField;
        public String strField;
    }

    @Test
    public void testGetFieldType() throws Exception {
        // Accessor for the primitive int field
        Accessor intAccessor = Accessor.getAccessor(Sample.class, "intField", false);
        assertEquals("Field type for intField should be int.class", int.class, intAccessor.getFieldType());

        // Accessor for the reference String field
        Accessor strAccessor = Accessor.getAccessor(Sample.class, "strField", false);
        assertEquals("Field type for strField should be String.class", String.class, strAccessor.getFieldType());
    }
}
