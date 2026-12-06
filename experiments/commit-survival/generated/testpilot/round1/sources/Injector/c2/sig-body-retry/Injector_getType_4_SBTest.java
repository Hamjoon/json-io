package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Injector#getType()}.
 */
public class Injector_getType_4_SBTest {

    @Test
    public void testGetType() throws Exception {
        // Simple class with fields of different types
        class TestClass {
            public String name;
            private int count;
        }

        // Obtain the reflective Field objects
        java.lang.reflect.Field stringField = TestClass.class.getField("name");          // public field
        java.lang.reflect.Field intField    = TestClass.class.getDeclaredField("count"); // private field

        // Mock the JsonReader dependency required by Injector's constructor
        JsonReader mockReader = Mockito.mock(JsonReader.class);

        // The Injector constructor expects: Field, MethodHandle, String fieldName, String fieldTypeName
        // We can safely pass null for the MethodHandle (no setter) and the appropriate
        // name/type strings – they are not used by getType().
        Injector stringInjector = new Injector(stringField, null,
                                               stringField.getName(),
                                               stringField.getType().getName());

        Injector intInjector = new Injector(intField, null,
                                            intField.getName(),
                                            intField.getType().getName());

        // Verify that getType() returns the exact declared type of the field
        assertEquals("Injector should return the field's declared type (String).",
                     String.class, stringInjector.getType());

        assertEquals("Injector should return the field's declared type (int).",
                     int.class, intInjector.getType());
    }
}
