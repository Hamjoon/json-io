package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.invoke.MethodHandle;

public class Accessor_getFieldOrMethodName_11_SBTest {

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // Arrange: create an Accessor instance using the full constructor.
        // The constructor signature is:
        // Accessor(Field field, MethodHandle methodHandle,
        //          String fieldOrMethodName, String className,
        //          boolean isMethod, boolean isStatic)
        // For this test we only care about the fieldOrMethodName, so the other
        // arguments can be safely set to null / false.
        Accessor accessor = new Accessor(
                null,               // Field
                null,               // MethodHandle
                null,               // fieldOrMethodName (will be injected later)
                null,               // className
                false,              // isMethod
                false);             // isStatic

        // Inject a known field/method name into the private field.
        Field nameField = Accessor.class.getDeclaredField("fieldOrMethodName");
        nameField.setAccessible(true);
        String expectedName = "sampleFieldOrMethod";
        nameField.set(accessor, expectedName);

        // Act: retrieve the name via the public getter.
        String actualName = accessor.getFieldOrMethodName();

        // Assert: the getter should return the value we injected.
        assertEquals("The accessor should return the injected field/method name",
                     expectedName, actualName);
    }
}
