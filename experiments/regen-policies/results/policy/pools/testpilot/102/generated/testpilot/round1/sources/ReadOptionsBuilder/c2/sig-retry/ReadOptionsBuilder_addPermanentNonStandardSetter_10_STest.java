package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonStandardSetter_10_STest {

    // Simple bean with a public field and no setter method.
    public static class TestBean {
        public int actualField;
        // default constructor required for deserialization
        public TestBean() {}
    }

    @Test
    public void testAddPermanentNonStandardSetter() {
        // Arrange: create a builder and register a non‑standard setter mapping
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addPermanentNonStandardSetter(TestBean.class, "actualField", "aliasField");

        // Act: deserialize JSON that uses the alias name
        ReadOptions options = builder.build();
        String json = "{\"aliasField\":42}";

        // JsonReader in the current version uses the `read` method rather than `jsonToJava`.
        TestBean result = (TestBean) JsonReader.read(json, options);

        // Assert: the alias was correctly mapped to the real field
        assertNotNull("Deserialized bean should not be null", result);
        assertEquals("Field 'actualField' should be set via alias 'aliasField'",
                     42, result.actualField);
    }
}
