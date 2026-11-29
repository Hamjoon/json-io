package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Injector_inject_3_STest {

    // Simple POJO with a private field and a setter method
    public static class TestClass {
        private String value;

        public String getValue() {
            return value;
        }

        // setter used for method‑based injection
        public void setValue(String value) {
            this.value = value;
        }
    }

    // POJO with a final field – injection should fail and throw JsonIoException
    public static class FinalClass {
        private final String finalValue = "initial";

        public String getFinalValue() {
            return finalValue;
        }
    }

    @Test
    public void testInject() throws Exception {
        // ----- FIELD INJECTION SUCCESS -----
        TestClass target = new TestClass();
        Field field = TestClass.class.getDeclaredField("value");
        // Injector(Field, String, String, boolean) – the extra arguments are not used for simple field injection,
        // so we pass nulls and false.
        Injector fieldInjector = new Injector(field, null, null, false);
        fieldInjector.inject(target, "fieldInject");
        assertEquals("fieldInject", target.getValue());

        // ----- METHOD INJECTION SUCCESS -----
        Method setter = TestClass.class.getDeclaredMethod("setValue", String.class);
        // Convert the setter Method to a MethodHandle for the constructor that expects it.
        MethodHandle mh = MethodHandles.lookup().unreflect(setter);
        // Injector(Field, MethodHandle, String, String) – the Field argument is not needed for method injection,
        // so we pass null for it and also null for the two String arguments.
        Injector methodInjector = new Injector(null, mh, null, null);
        methodInjector.inject(target, "methodInject");
        assertEquals("methodInject", target.getValue());

        // ----- INJECTION FAILURE ON FINAL FIELD -----
        FinalClass finalTarget = new FinalClass();
        Field finalField = FinalClass.class.getDeclaredField("finalValue");
        // Same constructor as field injection – extra args are irrelevant.
        Injector finalInjector = new Injector(finalField, null, null, false);
        try {
            finalInjector.inject(finalTarget, "newValue");
            fail("Expected JsonIoException when injecting a final field");
        } catch (JsonIoException expected) {
            // Expected exception – verify that the original value is unchanged
            assertEquals("initial", finalTarget.getFinalValue());
        }
    }
}
