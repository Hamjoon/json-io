package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#createFieldAccessor(Field, String)}.
 */
public class Accessor_createFieldAccessor_1_STest {

    @Test
    public void testCreateFieldAccessor() throws Exception {
        // Simple class with fields of various visibility and modifiers
        class TestClass {
            private int    x = 5;
            public final String y = "hello";
            static double z = 3.14;
        }

        TestClass instance = new TestClass();

        // ----- Instance private field -----
        Field fieldX = TestClass.class.getDeclaredField("x");
        Accessor accessorX = Accessor.createFieldAccessor(fieldX, "TestClass.x");
        assertNotNull("Accessor for private field 'x' should not be null", accessorX);

        // initial value
        assertEquals("Initial value of field 'x' should be 5",
                5, ((Integer) accessorX.getValue(instance)).intValue());
        // set new value
        accessorX.setValue(instance, 10);
        assertEquals("After setting, value of field 'x' should be 10",
                10, ((Integer) accessorX.getValue(instance)).intValue());

        // ----- Instance final field -----
        Field fieldY = TestClass.class.getDeclaredField("y");
        Accessor accessorY = Accessor.createFieldAccessor(fieldY, "TestClass.y");
        assertNotNull("Accessor for final field 'y' should not be null", accessorY);

        // final fields are readable
        assertEquals("Value of final field 'y' should be 'hello'",
                "hello", accessorY.getValue(instance));
        // attempting to set a final field may throw or be ignored – we only verify it remains unchanged
        try {
            accessorY.setValue(instance, "world");
        } catch (Exception ignored) {
            // some implementations throw; ignore for the purpose of this test
        }
        assertEquals("Final field 'y' should remain unchanged after set attempt",
                "hello", accessorY.getValue(instance));

        // ----- Static field -----
        Field fieldZ = TestClass.class.getDeclaredField("z");
        Accessor accessorZ = Accessor.createFieldAccessor(fieldZ, "TestClass.z");
        assertNotNull("Accessor for static field 'z' should not be null", accessorZ);

        // static fields are accessed with a null target
        assertEquals("Initial static field 'z' value",
                3.14, ((Double) accessorZ.getValue(null)).doubleValue(), 0.000001);
        accessorZ.setValue(null, 2.71);
        assertEquals("After setting, static field 'z' value",
                2.71, ((Double) accessorZ.getValue(null)).doubleValue(), 0.000001);
    }
}
