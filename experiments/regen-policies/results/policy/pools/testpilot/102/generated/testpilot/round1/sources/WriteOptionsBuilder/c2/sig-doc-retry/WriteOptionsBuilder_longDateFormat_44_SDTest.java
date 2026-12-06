package com.cedarsoftware.io;

import com.cedarsoftware.util.io.WriteOptionsBuilder;
import com.cedarsoftware.util.io.WriteOptions;
import com.cedarsoftware.util.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Date;

public class WriteOptionsBuilder_longDateFormat_44_SDTest {

    @Test
    public void testLongDateFormat() {
        // Arrange – a known date (epoch)
        Date epoch = new Date(0L);

        // Act – build options with longDateFormat enabled and serialize the date
        WriteOptions longDateOptions = WriteOptionsBuilder.builder()
                                                          .longDateFormat()
                                                          .build();
        String longDateJson = JsonWriter.objectToJson(epoch, longDateOptions);

        // Assert – the JSON output should be the number of seconds since epoch (0 for the epoch)
        assertEquals("0", longDateJson);

        // Act – serialize the same date with default options (no longDateFormat)
        WriteOptions defaultOptions = WriteOptionsBuilder.builder()
                                                         .build();
        String defaultJson = JsonWriter.objectToJson(epoch, defaultOptions);

        // Assert – default JSON should not be a plain number and should contain the typical date marker
        assertThat(defaultJson, Matchers.not(Matchers.equalTo("0")));
        assertThat(defaultJson, Matchers.containsString("Date"));
    }
}
