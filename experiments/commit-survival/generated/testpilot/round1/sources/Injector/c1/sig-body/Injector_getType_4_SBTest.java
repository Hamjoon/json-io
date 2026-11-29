package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

public class Injector_getType_4_SBTest {

    // Helper class with fields of different types
    private static class Dummy {
        static String staticStringField;
        int instanceIntField;
    }

    @Test
    public void testGetType() throws Exception {
        // ----- Test static field -----
        Field staticField = Dummy.class.getDeclaredField("staticStringField");
        Injector staticInjector = new Injector(staticField, null, "testValue");
        // Verify that getType returns the exact type of the static field
        assertThat(staticInjector.getType(), Matchers.is(String.class));

        // ----- Test instance (non‑static) field -----
        Dummy dummyInstance = new Dummy();
        Field instanceField = Dummy.class.getDeclaredField("instanceIntField");
        Injector instanceInjector = new Injector(instanceField, dummyInstance, 123);
        // Verify that getType returns the primitive type of the instance field
        assertThat(instanceInjector.getType(), Matchers.is(int.class));
    }
}
