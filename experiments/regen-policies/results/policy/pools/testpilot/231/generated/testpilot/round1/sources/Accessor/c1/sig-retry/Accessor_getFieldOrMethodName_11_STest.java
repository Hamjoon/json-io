package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Accessor_getFieldOrMethodName_11_STest {

    @Test
    public void testGetFieldOrMethodName() {
        // Simple bean with a public field and a public getter method
        class SampleBean {
            public int field;
            public int getField() { return field; }
        }

        // Accessor for the field – the third argument indicates that we are looking for a field
        Accessor fieldAccessor = Accessor.getAccessor(SampleBean.class, "field", false);
        assertNotNull("Field accessor should not be null", fieldAccessor);
        assertEquals("field", fieldAccessor.getFieldOrMethodName());

        // Accessor for the getter method – the third argument indicates that we are looking for a method
        Accessor methodAccessor = Accessor.getAccessor(SampleBean.class, "getField", true);
        assertNotNull("Method accessor should not be null", methodAccessor);
        assertEquals("getField", methodAccessor.getFieldOrMethodName());
    }
}
