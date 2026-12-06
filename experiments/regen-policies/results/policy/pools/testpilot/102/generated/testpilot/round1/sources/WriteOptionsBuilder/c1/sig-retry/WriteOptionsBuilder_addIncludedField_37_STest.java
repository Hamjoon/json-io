package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addIncludedField(Class, String)}.
 */
public class WriteOptionsBuilder_addIncludedField_37_STest {

    // Simple POJO used for the test
    public static class TestClass {
        public String a;
        public String b;
    }

    @Test
    public void testAddIncludedField() {
        // Arrange: create a builder and add an included field for TestClass
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addIncludedField(TestClass.class, "a");

        // Act: build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert: retrieve the included‑fields set for TestClass
        Set<String> fields = options.getIncludedFields(TestClass.class);
        assertNotNull("Field set for TestClass should not be null", fields);
        // The set should contain exactly the field we added
        assertThat("Field set should contain only the added field", fields, Matchers.contains("a"));
    }
}
