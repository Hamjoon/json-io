package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.StringWriter;
import java.time.Duration;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DurationWriter_writePrimitiveForm_1_STest {

    @Test
    public void testWritePrimitiveForm() throws Exception {
        // Arrange: a Duration instance, a StringWriter to capture output, and a mocked WriterContext.
        Duration duration = Duration.ofHours(1).plusMinutes(2).plusSeconds(3); // PT1H2M3S
        StringWriter output = new StringWriter();
        WriterContext context = Mockito.mock(WriterContext.class);

        // Act: invoke the writer.
        DurationWriter writer = new DurationWriter();
        writer.writePrimitiveForm(duration, output, context);

        // Assert: the JSON representation is either a quoted ISO‑8601 string or the total seconds.
        String json = output.toString();
        assertThat(json,
                anyOf(
                        is("\"PT1H2M3S\""),          // quoted ISO‑8601 form
                        is("3723")                  // total seconds as a number
                ));
    }
}
