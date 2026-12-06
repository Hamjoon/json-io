package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class GetMethodAccessorFactory_buildAccessor_1_STest {

    // Simple POJO used for the test
    public static class Sample {
        private String name = "testValue";

        public String getName() {
            return name;
        }
    }

    @Test
    public void testBuildAccessor() throws Exception {
        // Arrange – obtain the field we want an accessor for
        Field field = Sample.class.getDeclaredField("name");

        // No non‑standard getters for this test
        Map<Class<?>, Map<String, String>> nonStandardGetters = Collections.emptyMap();

        // Act – build the accessor using the factory
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, "name");

        // Assert – the accessor should retrieve the value via the getter method
        assertNotNull("Accessor should not be null", accessor);

        Sample instance = new Sample();

        // The Accessor implementation in json‑io exposes the value through the
        // `getValue(Object)` method (the older `get(Object)` signature was removed
        // in recent versions).  Use the appropriate method to obtain the value.
        Object value = accessor.getValue(instance);

        assertEquals("Accessor should return the value from getName()", "testValue", value);
    }
}
