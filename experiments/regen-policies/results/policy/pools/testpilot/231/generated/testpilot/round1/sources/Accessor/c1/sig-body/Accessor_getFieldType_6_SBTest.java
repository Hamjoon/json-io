package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class Accessor_getFieldType_6_SBTest {

    @Test
    public void testGetFieldType() throws Exception {
        // Sample class with a variety of field types
        class Sample {
            public int intField;
            public String strField;
            private List<String> listField;
            static double staticField;
            final boolean finalField = true;
        }

        // int field
        Field intField = Sample.class.getField("intField");
        Accessor intAccessor = new Accessor(intField);
        assertEquals(int.class, intAccessor.getFieldType());

        // String field
        Field strField = Sample.class.getField("strField");
        Accessor strAccessor = new Accessor(strField);
        assertEquals(String.class, strAccessor.getFieldType());

        // List field (private, need to make accessible)
        Field listField = Sample.class.getDeclaredField("listField");
        listField.setAccessible(true);
        Accessor listAccessor = new Accessor(listField);
        assertEquals(List.class, listAccessor.getFieldType());

        // static double field
        Field staticField = Sample.class.getDeclaredField("staticField");
        Accessor staticAccessor = new Accessor(staticField);
        assertEquals(double.class, staticAccessor.getFieldType());

        // final boolean field
        Field finalField = Sample.class.getDeclaredField("finalField");
        Accessor finalAccessor = new Accessor(finalField);
        assertEquals(boolean.class, finalAccessor.getFieldType());
    }
}
