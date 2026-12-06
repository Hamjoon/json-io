package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests for {@link Resolver#createJavaFromJson(Object)} covering the three
 * distinct branches in the method: handling of an Object array, a JsonObject,
 * and any other value (passed through unchanged).
 *
 * The {@code Resolver} class is abstract, therefore we cannot instantiate it
 * directly.  Instead we create a mock that calls real methods for the concrete
 * implementation (using {@code CALLS_REAL_METHODS}) and stub the abstract
 * {@code createInstance(JsonObject)} method where needed.
 */
public class Resolver_createJavaFromJson_15_SBTest {

    /** Simple bean with a no‑arg constructor used for the JsonObject branch. */
    public static class SimpleBean {
        // no fields needed for this test
    }

    @Test
    public void testCreateJavaFromJson() {
        // ----- 1. Object[] branch -------------------------------------------------
        // Mock that calls real methods for non‑abstract behaviour.
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);

        Object[] originalArray = new Object[]{"a", 1, true};
        Object arrayResult = resolver.createJavaFromJson(originalArray);
        // The method should return the exact same array instance.
        assertSame("Array branch should return the original array instance",
                originalArray, arrayResult);

        // ----- 2. Non‑JsonObject, non‑array branch (pass‑through) -------------------
        String originalString = "test string";
        Object stringResult = resolver.createJavaFromJson(originalString);
        // The method should return the original object unchanged.
        assertSame("Pass‑through branch should return the original object",
                originalString, stringResult);

        // ----- 3. JsonObject branch ------------------------------------------------
        // Create another mock that also calls real methods so we can stub
        // the protected abstract createInstance method.
        Resolver jsonResolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);

        SimpleBean expectedBean = new SimpleBean();
        // Stub the abstract createInstance method to return our known bean.
        Mockito.doReturn(expectedBean)
               .when(jsonResolver)
               .createInstance(Mockito.any(JsonObject.class));

        JsonObject jsonObject = new JsonObject(); // content irrelevant for this test
        Object beanResult = jsonResolver.createJavaFromJson(jsonObject);

        // The result should be the bean we stubbed.
        assertSame("JsonObject branch should return the instance created by createInstance",
                expectedBean, beanResult);

        // Verify that createInstance was indeed invoked with the supplied JsonObject.
        Mockito.verify(jsonResolver, Mockito.times(1)).createInstance(jsonObject);
    }
}
