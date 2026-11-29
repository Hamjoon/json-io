package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_SDTest {

    // Simple POJO used for the alias test
    public static class TestBean {
        public String value;
        // No‑arg constructor required by json‑io
        public TestBean() {}
    }

    @Test
    public void testAliasTypeName() {
        // Register the alias "TB" for TestBean.class
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .aliasTypeName(TestBean.class, "TB");

        // JSON that uses the alias instead of the fully‑qualified class name
        String json = "{\"@type\":\"TB\",\"value\":\"hello world\"}";

        // Deserialize using the options built above
        Object result = JsonReader.jsonToJava(json, builder.build());

        // Verify that the alias was correctly resolved to TestBean
        assertTrue("Result should be an instance of TestBean", result instanceof TestBean);
        TestBean bean = (TestBean) result;
        assertEquals("hello world", bean.value);
    }
}
