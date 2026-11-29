package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ResolverImpl;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_createJavaFromJson_15_SBTest {

    @Test
    public void testCreateJavaFromJson() {
        // Resolver is abstract – use the concrete implementation provided by the library.
        Resolver resolver = new ResolverImpl();

        // ----- 1. Primitive / non‑JSON object -----
        String literal = "just a string";
        Object resultLiteral = resolver.createJavaFromJson(literal);
        // The resolver should return the same object unchanged.
        assertSame("Literal objects must be returned unchanged", literal, resultLiteral);

        // ----- 2. Array handling -----
        Integer[] numbers = new Integer[] { 1, 2, 3 };
        Object resultArray = resolver.createJavaFromJson(numbers);
        // For an array the resolver wraps it in a JsonObject internally but must return the original array.
        assertSame("Array objects must be returned unchanged", numbers, resultArray);

        // ----- 3. JsonObject handling -----
        // Simple POJO used for the test.
        class SimpleBean {
            public int value = 99;
        }
        SimpleBean bean = new SimpleBean();

        // Build a JsonObject that pretends to have been read from JSON.
        JsonObject jsonObject = new JsonObject();
        jsonObject.setTarget(bean);               // the object that should be populated
        // No need to populate a map – we only verify that the resolver does not throw
        // and returns a non‑null instance of the expected type.

        Object resultBean = resolver.createJavaFromJson(jsonObject);
        assertNotNull("Result of JsonObject processing must not be null", resultBean);
        assertTrue("Result must be an instance of SimpleBean", resultBean instanceof SimpleBean);
        // The returned instance should at least have the default field value.
        SimpleBean returnedBean = (SimpleBean) resultBean;
        assertEquals("Field 'value' should retain its default after processing", 99, returnedBean.value);
    }
}
