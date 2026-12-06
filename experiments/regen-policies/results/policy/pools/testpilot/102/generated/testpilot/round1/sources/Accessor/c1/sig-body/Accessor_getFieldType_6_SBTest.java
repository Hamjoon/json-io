package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Accessor_getFieldType_6_SBTest {

    @Test
    public void testGetFieldType() throws Exception {
        // Sample class with fields of different types
        class Sample {
            public String name;
            private int count;
        }

        // Test a reference type field
        Field stringField = Sample.class.getField("name");
        Accessor stringAccessor = Accessor.class
                .getDeclaredConstructor(Field.class)
                .newInstance(stringField);
        assertEquals("Field type should be String", String.class, stringAccessor.getFieldType());

        // Test a primitive type field
        Field intField = Sample.class.getDeclaredField("count");
        Accessor intAccessor = Accessor.class
                .getDeclaredConstructor(Field.class)
                .newInstance(intField);
        assertEquals("Field type should be int (primitive)", int.class, intAccessor.getFieldType());
    }
}
