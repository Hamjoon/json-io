package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Accessor_getFieldOrMethodName_11_SBTest {

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // Arrange: create an Accessor instance and inject a known field/method name
        Accessor accessor = new Accessor();                     // assumes a no‑arg constructor is available
        Field nameField = Accessor.class.getDeclaredField("fieldOrMethodName");
        nameField.setAccessible(true);
        String expectedName = "sampleFieldOrMethod";
        nameField.set(accessor, expectedName);

        // Act: retrieve the name via the public getter
        String actualName = accessor.getFieldOrMethodName();

        // Assert: the getter should return the value we injected
        assertEquals("The accessor should return the injected field/method name", expectedName, actualName);
    }
}
