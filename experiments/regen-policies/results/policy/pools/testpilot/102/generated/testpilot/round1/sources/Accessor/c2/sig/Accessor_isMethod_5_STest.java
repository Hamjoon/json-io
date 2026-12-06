package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#isMethod()}.
 */
public class Accessor_isMethod_5_STest {

    // Simple class used for reflection in the test
    private static class Sample {
        public int value;

        public void doSomething() {
            // no‑op
        }
    }

    @Test
    public void testIsMethod() throws Exception {
        // Obtain a Field and a Method from the Sample class
        Field field = Sample.class.getDeclaredField("value");
        Method method = Sample.class.getDeclaredMethod("doSomething");

        // Create Accessor instances for each member
        Accessor fieldAccessor = new Accessor(field);
        Accessor methodAccessor = new Accessor(method);

        // Verify that isMethod() correctly distinguishes between them
        assertThat("Field accessor should report isMethod() == false",
                fieldAccessor.isMethod(), Matchers.is(false));

        assertThat("Method accessor should report isMethod() == true",
                methodAccessor.isMethod(), Matchers.is(true));
    }
}
