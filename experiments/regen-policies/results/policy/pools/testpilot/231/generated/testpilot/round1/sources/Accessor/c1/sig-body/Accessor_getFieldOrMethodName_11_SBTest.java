package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class Accessor_getFieldOrMethodName_11_SBTest {

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // Create a mock that calls real methods (so getFieldOrMethodName() will execute the actual code)
        Accessor accessor = Mockito.mock(Accessor.class, Mockito.CALLS_REAL_METHODS);

        // Access the private final field that stores the name
        Field nameField = Accessor.class.getDeclaredField("fieldOrMethodName");
        nameField.setAccessible(true);

        // Remove the final modifier so we can set a test value
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(nameField, nameField.getModifiers() & ~Modifier.FINAL);

        // Set the test name
        String expectedName = "myTestField";
        nameField.set(accessor, expectedName);

        // Verify that the accessor returns the name we injected
        assertEquals(expectedName, accessor.getFieldOrMethodName());
    }
}
