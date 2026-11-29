package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import java.util.Date;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_44_SDTest {

    @Test
    public void testLongDateFormat() {
        // Arrange – a known epoch date (0 milliseconds)
        Date epoch = new Date(0L);

        // Act – build options with longDateFormat enabled
        WriteOptionsBuilder builder = WriteOptions.builder();          // obtain the builder from WriteOptions
        WriteOptionsBuilder returned = builder.longDateFormat();      // should return the same builder
        WriteOptions options = builder.build();                       // build the WriteOptions instance

        // Assert – the builder returns itself for fluent chaining
        assertSame("longDateFormat() must return the same builder instance for chaining",
                builder, returned);

        // Serialize the date using the options
        String json = JsonWriter.objectToJson(epoch, options);

        // The JSON output must be the number of **seconds** since the epoch (0 seconds)
        assertEquals("When longDateFormat() is enabled the Date should be written as a long (seconds since epoch)",
                "0", json);
    }
}
