package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Injector#getDisplayName()}.
 */
public class Injector_getDisplayName_7_STest {

    /** Simple class used to obtain a field and a method for the test. */
    public static class Sample {
        public int myField;

        public void setMyField(int v) {
            this.myField = v;
        }
    }

    @Test
    public void testGetDisplayName() throws Exception {
        // ----- field injector -------------------------------------------------
        Field field = Sample.class.getDeclaredField("myField");
        // Injector has a constructor that takes a Field and a target object.
        Constructor<Injector> fieldCtor = Injector.class.getDeclaredConstructor(Field.class, Object.class);
        fieldCtor.setAccessible(true);
        Injector fieldInjector = fieldCtor.newInstance(field, null);

        String fieldDisplay = fieldInjector.getDisplayName();

        // The display name should contain the fully‑qualified class name and end with the field name.
        assertThat(fieldDisplay, Matchers.allOf(
                Matchers.containsString(Sample.class.getName()),
                Matchers.endsWith(".myField")
        ));

        // ----- method injector ------------------------------------------------
        Method method = Sample.class.getDeclaredMethod("setMyField", int.class);
        // Injector also has a constructor that takes a Method and a target object.
        Constructor<Injector> methodCtor = Injector.class.getDeclaredConstructor(Method.class, Object.class);
        methodCtor.setAccessible(true);
        Injector methodInjector = methodCtor.newInstance(method, null);

        String methodDisplay = methodInjector.getDisplayName();

        // The display name should contain the fully‑qualified class name and end with the method name.
        assertThat(methodDisplay, Matchers.allOf(
                Matchers.containsString(Sample.class.getName()),
                Matchers.endsWith(".setMyField")
        ));
    }
}
