package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link Accessor#getFieldType()}.
 *
 * The original test attempted to instantiate {@link Accessor} via a
 * non‑existent {@code Accessor(Field)} constructor, which caused a
 * {@code NoSuchMethodException}.  The {@code Accessor} class provides a
 * static factory method {@code get(Field)} that returns an appropriate
 * {@code Accessor} instance for the supplied field.  This test now uses that
 * factory method and verifies that {@code getFieldType()} returns the correct
 * type for both reference and primitive fields.
 */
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
        Accessor stringAccessor = Accessor.get(stringField);
        assertEquals("Field type should be String",
                     String.class,
                     stringAccessor.getFieldType());

        // Test a primitive type field
        Field intField = Sample.class.getDeclaredField("count");
        Accessor intAccessor = Accessor.get(intField);
        assertEquals("Field type should be int (primitive)",
                     int.class,
                     intAccessor.getFieldType());
    }
}
