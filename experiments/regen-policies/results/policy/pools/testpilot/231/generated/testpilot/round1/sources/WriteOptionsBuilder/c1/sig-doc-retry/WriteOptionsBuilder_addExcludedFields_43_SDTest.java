package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.util.Collections;
import java.util.Collection;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_43_SDTest {

    /** Simple POJO used for serialization testing. */
    public static class Sample {
        public String keep = "keepMe";
        public String hide = "hideMe";
    }

    @Test
    public void testAddExcludedFields() {
        // Arrange – create a builder and tell it to exclude the field "hide" for Sample.class
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> excluded = Collections.singleton("hide");
        builder.addExcludedFields(Sample.class, excluded);

        // Act – serialize a Sample instance using the built options
        Sample sample = new Sample();
        WriteOptions options = builder.build();

        // JsonWriter does not expose a static objectToJson method that accepts WriteOptions
        // in the current version of the library. Instead, create an instance with the
        // options and use its write() method.
        JsonWriter writer = new JsonWriter(options);
        String json = writer.write(sample);

        // Assert – the JSON must contain the kept field and must NOT contain the excluded field
        assertTrue("JSON should contain the kept field", json.contains("\"keep\""));
        assertFalse("JSON should NOT contain the excluded field", json.contains("\"hide\""));
    }
}
