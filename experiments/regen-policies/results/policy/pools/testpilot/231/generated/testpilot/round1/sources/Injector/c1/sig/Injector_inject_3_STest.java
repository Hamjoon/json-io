package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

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
        Injector fieldInjector = new Injector(field);
        fieldInjector.inject(target, "fieldInject");
        assertEquals("fieldInject", target.getValue());

        // ----- METHOD INJECTION SUCCESS -----
        Method setter = TestClass.class.getDeclaredMethod("setValue", String.class);
        Injector methodInjector = new Injector(setter);
        methodInjector.inject(target, "methodInject");
        assertEquals("methodInject", target.getValue());

        // ----- INJECTION FAILURE ON FINAL FIELD -----
        FinalClass finalTarget = new FinalClass();
        Field finalField = FinalClass.class.getDeclaredField("finalValue");
        Injector finalInjector = new Injector(finalField);
        try {
            finalInjector.inject(finalTarget, "newValue");
            fail("Expected JsonIoException when injecting a final field");
        } catch (JsonIoException expected) {
            // Expected exception – verify that the original value is unchanged
            assertEquals("initial", finalTarget.getFinalValue());
        }
    }
}
