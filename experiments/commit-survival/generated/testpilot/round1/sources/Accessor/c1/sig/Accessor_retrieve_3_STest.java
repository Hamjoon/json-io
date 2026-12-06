package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the {@link Accessor#retrieve(Object)} method for both field‑based and method‑based accessors.
 */
public class Accessor_retrieve_3_STest {

    // Simple bean used for the test
    private static class TestBean {
        private int secret;

        TestBean(int secret) {
            this.secret = secret;
        }

        public int getSecret() {
            return secret;
        }
    }

    @Test
    public void testRetrieve() throws Exception {
        // Arrange – create a bean with a known value
        TestBean bean = new TestBean(123);

        // ---- Field based Accessor -------------------------------------------------
        // Obtain the private field and make it accessible
        Field secretField = TestBean.class.getDeclaredField("secret");
        secretField.setAccessible(true);

        // Accessor does not expose a public constructor that takes a Field,
        // so we obtain the (likely) package‑private one via reflection.
        Constructor<Accessor> fieldCtor = Accessor.class.getDeclaredConstructor(Field.class);
        fieldCtor.setAccessible(true);
        Accessor fieldAccessor = fieldCtor.newInstance(secretField);

        // Act – retrieve the value via the field accessor
        Object fieldResult = fieldAccessor.retrieve(bean);

        // Assert – the field accessor should return the exact field value
        assertEquals("Field accessor should return the value of the private field",
                Integer.valueOf(123), fieldResult);

        // ---- Method based Accessor ------------------------------------------------
        // Obtain the public getter method
        Method getterMethod = TestBean.class.getDeclaredMethod("getSecret");
        getterMethod.setAccessible(true);

        // Again, use reflection to reach the (package‑private) constructor that accepts a Method
        Constructor<Accessor> methodCtor = Accessor.class.getDeclaredConstructor(Method.class);
        methodCtor.setAccessible(true);
        Accessor methodAccessor = methodCtor.newInstance(getterMethod);

        // Act – retrieve the value via the method accessor
        Object methodResult = methodAccessor.retrieve(bean);

        // Assert – the method accessor should return the value returned by the getter
        assertEquals("Method accessor should return the value from the getter method",
                Integer.valueOf(123), methodResult);
    }
}
