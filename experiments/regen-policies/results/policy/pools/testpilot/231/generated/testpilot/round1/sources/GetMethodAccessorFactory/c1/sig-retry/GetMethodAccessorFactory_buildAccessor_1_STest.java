package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link GetMethodAccessorFactory#buildAccessor(java.lang.reflect.Field, java.util.Map, String)}.
 */
public class GetMethodAccessorFactory_buildAccessor_1_STest {

    // Simple POJO used for the test
    public static class Sample {
        private String name = "testName";
        private int age = 42;

        public String getName() {
            return name;
        }

        // non‑standard getter name for the field "age"
        public int retrieveAge() {
            return age;
        }
    }

    @Test
    public void testBuildAccessor() throws Exception {
        // ------------------------------------------------------------
        // Arrange – obtain Field objects for the two fields we will test
        // ------------------------------------------------------------
        Field nameField = Sample.class.getDeclaredField("name");
        Field ageField  = Sample.class.getDeclaredField("age");

        // ------------------------------------------------------------
        // Arrange – create a factory instance
        // ------------------------------------------------------------
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        // ------------------------------------------------------------
        // Act – build an accessor for the standard getter (getName)
        // ------------------------------------------------------------
        Accessor nameAccessor = factory.buildAccessor(nameField,
                                                       new HashMap<>(),
                                                       "name");

        // ------------------------------------------------------------
        // Arrange – build a non‑standard getter map for the "age" field
        // ------------------------------------------------------------
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        Map<String, String> sampleFieldMap = new HashMap<>();
        sampleFieldMap.put("age", "retrieveAge"); // map field "age" → method "retrieveAge"
        nonStandardGetters.put(Sample.class, sampleFieldMap);

        // ------------------------------------------------------------
        // Act – build an accessor for the non‑standard getter
        // ------------------------------------------------------------
        Accessor ageAccessor = factory.buildAccessor(ageField,
                                                      nonStandardGetters,
                                                      "age");

        // ------------------------------------------------------------
        // Assert – verify that the accessors retrieve the expected values
        // ------------------------------------------------------------
        Sample instance = new Sample();

        // Use reflection to invoke the accessor's get method – this works
        // regardless of the exact signature of Accessor in the library version.
        Method getMethod = Accessor.class.getMethod("get", Object.class);

        Object nameValue = getMethod.invoke(nameAccessor, instance);
        assertThat(nameValue, Matchers.equalTo("testName"));

        Object ageValue = getMethod.invoke(ageAccessor, instance);
        assertThat(ageValue, Matchers.equalTo(42));
    }
}
