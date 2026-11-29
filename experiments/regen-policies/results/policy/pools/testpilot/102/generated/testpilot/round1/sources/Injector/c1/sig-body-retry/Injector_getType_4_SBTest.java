package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Injector#getType()}.
 */
public class Injector_getType_4_SBTest {

    @Test
    public void testGetType() throws Exception {
        // Sample class with fields of different types
        class Sample {
            private int intField;
            public String stringField;
        }

        // Verify that getType() returns the exact runtime type of the field

        // int field
        Field intFld = Sample.class.getDeclaredField("intField");
        // Use the constructor that accepts (Field, Object, String, String)
        Injector intInjector = new Injector(intFld, null, "", "");
        assertEquals("Injector should report int field type", int.class, intInjector.getType());

        // String field
        Field strFld = Sample.class.getDeclaredField("stringField");
        Injector strInjector = new Injector(strFld, null, "", "");
        assertEquals("Injector should report String field type", String.class, strInjector.getType());
    }
}
