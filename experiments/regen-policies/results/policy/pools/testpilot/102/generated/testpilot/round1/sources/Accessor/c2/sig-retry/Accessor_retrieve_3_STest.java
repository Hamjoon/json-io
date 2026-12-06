package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Accessor#retrieve(Object)}.
 */
public class Accessor_retrieve_3_STest {

    // Simple bean used for reflection tests
    private static class TestBean {
        private String value;

        public TestBean(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testRetrieve() throws Exception {
        // Arrange – create a bean instance
        TestBean bean = new TestBean("hello");

        // ---- Test field based accessor ----
        Field field = TestBean.class.getDeclaredField("value");
        // Obtain a MethodHandle that reads the field value
        MethodHandle fieldGetter = MethodHandles.lookup().unreflectGetter(field);
        // Build the Accessor using the full constructor signature
        Accessor fieldAccessor = new Accessor(
                field,                     // the reflected field
                fieldGetter,               // the MethodHandle for the field
                field.getName(),           // logical name
                field.getType().getName(), // type descriptor
                false,                     // isStatic – the field is instance based
                true                       // isAccessible – we make it accessible
        );
        Object fieldResult = fieldAccessor.retrieve(bean);
        assertEquals("Field accessor should return the field value", "hello", fieldResult);

        // ---- Test method based accessor ----
        Method getter = TestBean.class.getDeclaredMethod("getValue");
        // Obtain a MethodHandle that invokes the getter method
        MethodHandle methodHandle = MethodHandles.lookup().unreflect(getter);
        // Build the Accessor for a method (field argument is null)
        Accessor methodAccessor = new Accessor(
                null,                      // no field for a method accessor
                methodHandle,              // the MethodHandle for the method
                getter.getName(),          // logical name
                getter.getReturnType().getName(), // return type descriptor
                false,                     // isStatic – the method is instance based
                true                       // isAccessible – we make it accessible
        );
        Object methodResult = methodAccessor.retrieve(bean);
        assertEquals("Method accessor should return the getter value", "hello", methodResult);
    }
}
