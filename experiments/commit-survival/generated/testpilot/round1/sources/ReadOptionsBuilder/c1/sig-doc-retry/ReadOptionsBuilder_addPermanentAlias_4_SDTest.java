package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentAlias_4_SDTest {

    /**
     * Simple POJO used for the alias test.
     */
    public static class TestClass {
        public int x;               // field that will be populated from JSON
        public TestClass() {}       // no‑arg constructor required by Json‑io
    }

    @Test
    public void testAddPermanentAlias() {
        // -----------------------------------------------------------------
        // 1. Register a permanent alias for TestClass.
        // -----------------------------------------------------------------
        ReadOptionsBuilder.addPermanentAlias(TestClass.class, "TC");

        // -----------------------------------------------------------------
        // 2. Build a JSON string that uses the alias instead of the fully
        //    qualified class name. Json‑io uses the special "@type" property
        //    to indicate the target class.
        // -----------------------------------------------------------------
        String json = "{\"@type\":\"TC\",\"x\":42}";

        // -----------------------------------------------------------------
        // 3. Deserialize the JSON. Because we registered the alias, the
        //    JsonReader should resolve "TC" to TestClass.
        // -----------------------------------------------------------------
        ReadOptions options = new ReadOptionsBuilder().build();
        Object result = JsonReader.read(json, options);

        // -----------------------------------------------------------------
        // 4. Verify that the deserialized object is an instance of TestClass
        //    and that the field value was correctly populated.
        // -----------------------------------------------------------------
        assertTrue("Result should be an instance of TestClass", result instanceof TestClass);
        TestClass tc = (TestClass) result;
        assertEquals("Field 'x' should be populated from JSON", 42, tc.x);
    }
}
