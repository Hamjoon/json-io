package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Injector_create_2_SBTest {

    // Simple bean used for the test – use wrapper type to match Injector's lookup logic
    public static class SampleBean {
        public Integer number;

        // method that matches the signature expected by Injector.create
        public void setNumber(Integer number) {
            this.number = number;
        }
    }

    @Test
    public void testCreate() throws Exception {
        // Obtain the field we want to inject into
        Field field = SampleBean.class.getDeclaredField("number");

        // Positive case: method exists and is public, should return a non‑null Injector
        Injector injector = Injector.create(field, "setNumber", "uniqueField");
        assertNotNull("Injector should be created when a matching method exists", injector);

        // Negative case: method name does not exist, should return null
        Injector missing = Injector.create(field, "nonExistingMethod", "uniqueField");
        assertNull("Injector should be null when the method cannot be found", missing);
    }
}
