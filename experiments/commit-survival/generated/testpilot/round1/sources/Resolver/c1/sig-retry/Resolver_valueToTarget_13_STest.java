package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Resolver#valueToTarget(JsonObject)}.
 */
public class Resolver_valueToTarget_13_STest {

    /** Simple bean used for the test. */
    public static class TestBean {
        public String value;
    }

    @Test
    public void testValueToTarget() {
        // Arrange – a bean that will receive the value, a JsonObject that contains the data,
        // and a Resolver configured for that bean type.
        TestBean bean = new TestBean();
        JsonObject json = new JsonObject();
        json.put("value", "hello world");

        // MissingFieldHandler – for this test we simply ignore missing fields.
        // The functional interface expects three parameters (field name, the JsonObject,
        // and the target instance).  We provide a no‑op implementation.
        MissingFieldHandler missingHandler = (fieldName, jsonObject, target) -> {
            // no‑op
        };

        // Resolver is abstract; obtain a concrete instance via the factory method.
        Resolver resolver = Resolver.createResolver(bean, TestBean.class, missingHandler);

        // Act – invoke the method under test.
        boolean handled = resolver.valueToTarget(json);

        // Assert – the resolver should report that it handled the JsonObject
        // and the bean's field must be populated with the value from the JsonObject.
        assertThat("Resolver should report that it handled the JsonObject", handled, Matchers.is(true));
        assertThat("Bean field should be populated from JsonObject", bean.value, Matchers.is("hello world"));
    }
}
