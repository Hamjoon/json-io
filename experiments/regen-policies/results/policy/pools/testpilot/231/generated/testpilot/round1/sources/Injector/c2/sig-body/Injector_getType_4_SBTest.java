package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class Injector_getType_4_SBTest {

    @Test
    public void testGetType() {
        // A simple class with fields of different types
        class Sample {
            public String str;
            private int num;
        }

        try {
            // Test a reference‑type field
            Field strField = Sample.class.getField("str");
            Injector injectorStr = new Injector(strField, null);
            assertEquals("The type of the 'str' field should be String.class",
                         String.class, injectorStr.getType());

            // Test a primitive‑type field
            Field numField = Sample.class.getDeclaredField("num");
            Injector injectorNum = new Injector(numField, null);
            assertEquals("The type of the 'num' field should be int.class",
                         int.class, injectorNum.getType());

        } catch (Exception e) {
            fail("Unexpected exception while testing Injector#getType(): " + e);
        }
    }
}
