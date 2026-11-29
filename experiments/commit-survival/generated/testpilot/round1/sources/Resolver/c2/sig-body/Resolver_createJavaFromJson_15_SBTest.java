package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Resolver#createJavaFromJson(Object)} covering the three
 * distinct branches in the method: handling of an Object array, a JsonObject,
 * and any other value (passed through unchanged).
 */
public class Resolver_createJavaFromJson_15_SBTest {

    /** Simple bean with a no‑arg constructor used for the JsonObject branch. */
    public static class SimpleBean {
        // no fields needed for this test
    }

    @Test
    public void testCreateJavaFromJson() {
        // ----- 1. Object[] branch -------------------------------------------------
        Resolver resolver = new Resolver();

        Object[] originalArray = new Object[] { "a", 1, true };
        Object arrayResult = resolver.createJavaFromJson(originalArray);
        // The method should return the exact same array instance.
        assertSame("Array branch should return the original array instance", originalArray, arrayResult);

        // ----- 2. Non‑JsonObject, non‑array branch (pass‑through) -------------------
        String originalString = "test string";
        Object stringResult = resolver.createJavaFromJson(originalString);
        // The method should return the original object unchanged.
        assertSame("Pass‑through branch should return the original object", originalString, stringResult);

        // ----- 3. JsonObject branch ------------------------------------------------
        // We spy on Resolver so we can stub createInstance and verify that it is used.
        Resolver spyResolver = Mockito.spy(new Resolver());

        SimpleBean expectedBean = new SimpleBean();
        // Stub the protected createInstance method to return our known bean.
        Mockito.doReturn(expectedBean).when(spyResolver).createInstance(Mockito.any(JsonObject.class));

        JsonObject jsonObject = new JsonObject(); // minimal JsonObject; content is irrelevant for this test
        Object beanResult = spyResolver.createJavaFromJson(jsonObject);

        // The result should be the bean we stubbed.
        assertSame("JsonObject branch should return the instance created by createInstance", expectedBean, beanResult);

        // Verify that createInstance was indeed invoked with the supplied JsonObject.
        Mockito.verify(spyResolver, Mockito.times(1)).createInstance(jsonObject);
    }
}
