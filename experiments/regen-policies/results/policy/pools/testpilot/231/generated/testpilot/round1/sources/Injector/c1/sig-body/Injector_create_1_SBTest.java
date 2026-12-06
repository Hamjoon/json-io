package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class Injector_create_1_SBTest {

    // Simple class with a public, non‑final field
    public static class PublicSample {
        public int value = 0;
    }

    // Simple class with a private, non‑final field
    public static class PrivateSample {
        private String secret = "initial";
    }

    @Test
    public void testCreate() throws Exception {
        // ------------------------------------------------------------
        // 1. Test injection into a public, non‑final field using a MethodHandle
        // ------------------------------------------------------------
        PublicSample pub = new PublicSample();
        Field pubField = PublicSample.class.getDeclaredField("value");
        // Ensure the field is not already forced accessible (default is false)
        assertFalse("Field should not be accessible before create()", pubField.isAccessible());

        Injector pubInjector = Injector.create(pubField, "pubField");
        assertNotNull("Injector for public field must not be null", pubInjector);

        // Use reflection to call the (public) inject(Object target, Object value) method
        Method injectMethod = pubInjector.getClass().getMethod("inject", Object.class, Object.class);
        injectMethod.invoke(pubInjector, pub, 123);
        assertEquals("Public field should have been set via injector", 123, pub.value);

        // ------------------------------------------------------------
        // 2. Test injection into a private, non‑final field (accessibility forced)
        // ------------------------------------------------------------
        PrivateSample priv = new PrivateSample();
        Field privField = PrivateSample.class.getDeclaredField("secret");
        // The field is private, so isAccessible() will be false
        assertFalse("Private field should not be accessible before create()", privField.isAccessible());

        Injector privInjector = Injector.create(privField, "privField");
        assertNotNull("Injector for private field must not be null", privInjector);

        // Inject a new value
        injectMethod = privInjector.getClass().getMethod("inject", Object.class, Object.class);
        injectMethod.invoke(privInjector, priv, "changed");

        // Verify the private field now holds the new value (via reflection)
        privField.setAccessible(true);
        Object newValue = privField.get(priv);
        assertEquals("Private field should have been set via injector", "changed", newValue);
    }
}
