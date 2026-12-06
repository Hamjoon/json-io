package com.cedarsoftware.io.reflect;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Injector#getType()}.
 */
public class Injector_getType_4_STest {

    @Test
    public void testGetType() throws Exception {
        // ----- test data ----------------------------------------------------
        class Sample {
            public String name;                 // field to be injected
            public void setAge(Integer age) {} // method to be injected
        }

        // ----- field injector -----------------------------------------------
        Field nameField = Sample.class.getField("name");
        Injector fieldInjector = createInjector(nameField);
        assertEquals("Injector should report the field's type",
                String.class, fieldInjector.getType());

        // ----- method injector -----------------------------------------------
        Method setAgeMethod = Sample.class.getMethod("setAge", Integer.class);
        Injector methodInjector = createInjector(setAgeMethod);
        assertEquals("Injector should report the method's single parameter type",
                Integer.class, methodInjector.getType());
    }

    // ------------------------------------------------------------------------
    // Helper methods that hide the details of which constructor the Injector
    // class actually provides.  The test must work regardless of whether the
    // constructor takes only the reflective member or also a value argument.
    // ------------------------------------------------------------------------
    private static Injector createInjector(Field field) throws Exception {
        try {
            // most recent versions expose a (Field) ctor
            java.lang.reflect.Constructor<Injector> ctor = Injector.class.getDeclaredConstructor(Field.class);
            ctor.setAccessible(true);
            return ctor.newInstance(field);
        } catch (NoSuchMethodException ex) {
            // older versions required a (Field, Object) ctor
            java.lang.reflect.Constructor<Injector> ctor = Injector.class.getDeclaredConstructor(Field.class, Object.class);
            ctor.setAccessible(true);
            return ctor.newInstance(field, null);
        }
    }

    private static Injector createInjector(Method method) throws Exception {
        try {
            // most recent versions expose a (Method) ctor
            java.lang.reflect.Constructor<Injector> ctor = Injector.class.getDeclaredConstructor(Method.class);
            ctor.setAccessible(true);
            return ctor.newInstance(method);
        } catch (NoSuchMethodException ex) {
            // older versions required a (Method, Object) ctor
            java.lang.reflect.Constructor<Injector> ctor = Injector.class.getDeclaredConstructor(Method.class, Object.class);
            ctor.setAccessible(true);
            return ctor.newInstance(method, null);
        }
    }
}
