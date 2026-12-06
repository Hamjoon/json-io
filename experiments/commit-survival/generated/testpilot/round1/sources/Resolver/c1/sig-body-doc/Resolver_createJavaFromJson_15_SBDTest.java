package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_createJavaFromJson_15_SBDTest {

    /** Simple POJO used for the JsonObject → Java conversion test. */
    public static class TestBean {
        public String value;               // public field so json‑io can set it directly
        public TestBean() { }              // no‑arg constructor required by the resolver
    }

    @Test
    public void testCreateJavaFromJson() throws Exception {
        Resolver resolver = new Resolver();

        /* -------------------------------------------------
         * 1.  Array handling – the resolver must wrap the array
         *     in a JsonObject and push it onto its internal stack.
         * ------------------------------------------------- */
        Object[] array = new Object[] { "one", "two" };
        Object arrayResult = resolver.createJavaFromJson(array);
        // the method must return the original array instance
        assertSame("Array result should be the original array", array, arrayResult);

        // verify that a JsonObject wrapper was pushed onto the resolver's stack
        Field stackField = Resolver.class.getDeclaredField("stack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<JsonObject> stack = (Deque<JsonObject>) stackField.get(resolver);
        assertNotNull("Resolver stack must not be null", stack);
        assertFalse("Resolver stack must contain the wrapper", stack.isEmpty());

        JsonObject wrapper = stack.peek();               // top of the stack
        assertNotNull("Wrapper JsonObject must not be null", wrapper);
        // the wrapper must reference the original array as its target
        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        assertSame("Wrapper target must be the original array", array, targetField.get(wrapper));

        // and must store the same array as its jsonArray field
        Field jsonArrayField = JsonObject.class.getDeclaredField("jsonArray");
        jsonArrayField.setAccessible(true);
        Object[] storedArray = (Object[]) jsonArrayField.get(wrapper);
        assertArrayEquals("Wrapper jsonArray must equal the original array", array, storedArray);

        /* -------------------------------------------------
         * 2.  JsonObject handling – the resolver must create a
         *     Java instance of the class indicated in the JsonObject.
         * ------------------------------------------------- */
        JsonObject jo = new JsonObject();
        jo.setClassName(TestBean.class.getName());

        Map<String, Object> fields = new HashMap<>();
        fields.put("value", "hello world");
        jo.setFields(fields);

        Object beanResult = resolver.createJavaFromJson(jo);
        assertTrue("Result must be an instance of TestBean", beanResult instanceof TestBean);
        TestBean bean = (TestBean) beanResult;
        assertEquals("Field 'value' must be populated from JsonObject", "hello world", bean.value);

        /* -------------------------------------------------
         * 3.  Primitive handling – any non‑array, non‑JsonObject
         *     value must be returned unchanged.
         * ------------------------------------------------- */
        Integer primitive = 123;
        Object primResult = resolver.createJavaFromJson(primitive);
        assertSame("Primitive result must be the original object", primitive, primResult);
    }
}
