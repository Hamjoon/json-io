package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;

/**
 * Tests the {@code Accessor#retrieve(Object)} method.
 * The test covers:
 * <ul>
 *   <li>Successful invocation of a {@code MethodHandle}.</li>
 *   <li>Fallback to the underlying {@code Field} when the {@code MethodHandle} throws.</li>
 *   <li>Direct field access when the {@code MethodHandle} is {@code null}.</li>
 * </ul>
 */
public class Accessor_retrieve_3_SBTest {

    // Simple bean used for the test
    public static class TestBean {
        private int value;

        public TestBean(int value) {
            this.value = value;
        }
    }

    @Test
    public void testRetrieve() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a bean instance and the reflective objects that Accessor will use
        // -----------------------------------------------------------------
        TestBean bean = new TestBean(42);

        // The field that holds the value
        Field valueField = TestBean.class.getDeclaredField("value");
        valueField.setAccessible(true);

        // A MethodHandle that correctly reads the field (successful path)
        MethodHandle goodHandle = MethodHandles.lookup()
                .findGetter(TestBean.class, "value", int.class);

        // -----------------------------------------------------------------
        // Create an Accessor instance and inject the reflective members via reflection
        // -----------------------------------------------------------------
        // The real Accessor constructor requires several arguments; we can pass
        // placeholders because we will overwrite the private fields later via reflection.
        Accessor accessor = new Accessor(null, null, null, null, false, false);

        // Accessor's private fields: methodHandle and field
        Field mhField = Accessor.class.getDeclaredField("methodHandle");
        mhField.setAccessible(true);
        Field fldField = Accessor.class.getDeclaredField("field");
        fldField.setAccessible(true);

        // -----------------------------------------------------------------
        // 1) When a valid MethodHandle is present, retrieve should return its result
        // -----------------------------------------------------------------
        mhField.set(accessor, goodHandle);
        fldField.set(accessor, valueField);

        Object result = accessor.retrieve(bean);
        assertNotNull("Result should not be null when MethodHandle works", result);
        assertEquals("MethodHandle should return the bean's value", 42, ((Number) result).intValue());

        // -----------------------------------------------------------------
        // 2) When the MethodHandle throws, retrieve should fall back to the field
        // -----------------------------------------------------------------
        MethodHandle throwingHandle = Mockito.mock(MethodHandle.class);
        // Stub the invoke method to throw an exception regardless of arguments
        Mockito.doThrow(new RuntimeException("simulated failure"))
               .when(throwingHandle).invoke(Mockito.any());

        mhField.set(accessor, throwingHandle); // replace with the throwing mock

        Object fallbackResult = accessor.retrieve(bean);
        assertNotNull("Fallback result should not be null when MethodHandle fails", fallbackResult);
        assertEquals("Fallback should return the field's value", 42, ((Number) fallbackResult).intValue());

        // -----------------------------------------------------------------
        // 3) When there is no MethodHandle (null), retrieve should use the field directly
        // -----------------------------------------------------------------
        mhField.set(accessor, null); // remove the MethodHandle

        Object directResult = accessor.retrieve(bean);
        assertNotNull("Direct field result should not be null when MethodHandle is null", directResult);
        assertEquals("Direct field access should return the bean's value", 42, ((Number) directResult).intValue());
    }
}
