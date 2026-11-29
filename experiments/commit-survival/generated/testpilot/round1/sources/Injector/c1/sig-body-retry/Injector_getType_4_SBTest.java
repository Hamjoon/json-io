package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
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
        // Obtain a MethodHandle that can set the static field (null target is fine for static fields)
        MethodHandle staticSetter = MethodHandles.lookup().unreflectSetter(staticField);
        Injector staticInjector = new Injector(
                staticField,
                staticSetter,
                staticField.getName(),
                staticField.getType().getName()
        );
        // Verify that getType returns the exact type of the static field
        assertThat(staticInjector.getType(), Matchers.is(String.class));

        // ----- Test instance (non‑static) field -----
        Dummy dummyInstance = new Dummy();
        Field instanceField = Dummy.class.getDeclaredField("instanceIntField");
        // Obtain a MethodHandle that can set the instance field
        MethodHandle instanceSetter = MethodHandles.lookup().unreflectSetter(instanceField);
        Injector instanceInjector = new Injector(
                instanceField,
                instanceSetter,
                instanceField.getName(),
                instanceField.getType().getName()
        );
        // Verify that getType returns the primitive type of the instance field
        assertThat(instanceInjector.getType(), Matchers.is(int.class));
    }
}
