package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link Injector#getType()} method.
 *
 * The original test used a non‑existent two‑argument constructor.
 * The {@code Injector} class provides only the following constructors:
 *
 * <ul>
 *   <li>Injector(Field, MethodHandle, String, String)</li>
 *   <li>Injector(Field, String, String, boolean)</li>
 *   <li>Injector(Field, Object, String, String)</li>
 * </ul>
 *
 * For the purpose of this test we only need the {@code Field} to be stored,
 * so we use the {@code Injector(Field, Object, String, String)} constructor
 * and pass {@code null} for the auxiliary object and empty strings for the
 * name parameters. This satisfies the compiler and does not affect the
 * behaviour of {@code getType()}.
 */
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
            Injector injectorStr = new Injector(strField, null, "", "");
            assertEquals("The type of the 'str' field should be String.class",
                         String.class, injectorStr.getType());

            // Test a primitive‑type field
            Field numField = Sample.class.getDeclaredField("num");
            Injector injectorNum = new Injector(numField, null, "", "");
            assertEquals("The type of the 'num' field should be int.class",
                         int.class, injectorNum.getType());

        } catch (Exception e) {
            fail("Unexpected exception while testing Injector#getType(): " + e);
        }
    }
}
