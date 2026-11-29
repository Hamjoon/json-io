package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class Resolver_createJavaFromJson_15_SDTest {

    /**
     * Simple bean used for the test.  The json‑io library creates an instance of this class
     * when it sees a JsonObject that contains an "@type" entry with the fully‑qualified class name.
     */
    public static class MyBean {
        public String value;          // public field – json‑io sets it directly
        public MyBean() {}           // no‑arg constructor required by the library
    }

    @Test
    public void testCreateJavaFromJson() {
        Resolver resolver = new Resolver();

        // -----------------------------------------------------------------
        // 1.  Primitive values are returned unchanged.
        // -----------------------------------------------------------------
        Integer primitive = 123;
        Object primitiveResult = resolver.createJavaFromJson(primitive);
        assertTrue("Primitive should be returned unchanged", primitiveResult instanceof Integer);
        assertEquals("Primitive value should be unchanged", primitive, primitiveResult);

        // -----------------------------------------------------------------
        // 2.  A JsonObject that describes a bean should be turned into that bean.
        // -----------------------------------------------------------------
        JsonObject jsonBean = new JsonObject();
        // json‑io uses the special "@type" key to indicate the target Java class.
        jsonBean.put("@type", MyBean.class.getName());
        jsonBean.put("value", "hello world");

        Object beanResult = resolver.createJavaFromJson(jsonBean);
        assertTrue("Result should be an instance of MyBean", beanResult instanceof MyBean);
        MyBean bean = (MyBean) beanResult;
        assertEquals("Field 'value' should be populated from JSON", "hello world", bean.value);
    }
}
