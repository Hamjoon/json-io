package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class GetMethodAccessorFactory_buildAccessor_1_STest {

    // Simple POJO used for the test
    public static class Sample {
        private String name;
        private int    age;

        public Sample(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Standard getter – should be found when no non‑standard map is supplied
        public String getName() {
            return name;
        }

        // Non‑standard getter – will be used when the map tells the factory to do so
        public int retrieveAge() {
            return age;
        }
    }

    @Test
    public void testBuildAccessor() throws Exception {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        // -----------------------------------------------------------------
        // 1️⃣  Test the default (standard) getter discovery
        // -----------------------------------------------------------------
        Field nameField = Sample.class.getDeclaredField("name");
        Accessor nameAccessor = factory.buildAccessor(nameField,
                                                      new HashMap<>(),
                                                      "name");

        Sample s1 = new Sample("Alice", 30);
        // The accessor should invoke Sample#getName()
        assertThat(nameAccessor.get(s1), is("Alice"));

        // -----------------------------------------------------------------
        // 2️⃣  Test the non‑standard getter handling via the map argument
        // -----------------------------------------------------------------
        Field ageField = Sample.class.getDeclaredField("age");

        // Build the map: for Sample.class the logical field "age" is accessed via "retrieveAge"
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        Map<String, String> sampleMap = new HashMap<>();
        sampleMap.put("age", "retrieveAge");
        nonStandardGetters.put(Sample.class, sampleMap);

        Accessor ageAccessor = factory.buildAccessor(ageField,
                                                     nonStandardGetters,
                                                     "age");

        Sample s2 = new Sample("Bob", 42);
        // The accessor should invoke Sample#retrieveAge()
        assertThat(ageAccessor.get(s2), is(42));
    }
}
