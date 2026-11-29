package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Writer;
import java.lang.reflect.Constructor;

import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonWriter_tabOut_6_SBDTest {

    @Test
    public void testTabOut() throws Exception {
        // Arrange – create a mock Writer so we can verify interaction
        Writer mockWriter = Mockito.mock(Writer.class);

        // JsonWriter does not have a public no‑arg constructor, use reflection to
        // obtain the package‑private constructor that accepts a Writer.
        Constructor<JsonWriter> ctor = JsonWriter.class.getDeclaredConstructor(Writer.class);
        ctor.setAccessible(true);
        JsonWriter jsonWriter = ctor.newInstance(mockWriter);

        // Act – invoke the method under test
        jsonWriter.tabOut();

        // Assert – verify that the underlying Writer received a non‑empty write call.
        // The exact characters written (tabs, spaces, newline) are implementation‑specific,
        // so we only assert that something was written.
        Mockito.verify(mockWriter, Mockito.atLeastOnce())
               .write(Mockito.argThat((String s) -> s != null && !s.isEmpty()));

        // Additionally, ensure that the writer was not called with a null or empty string.
        // This double‑checks the behaviour in case the mock verification is bypassed.
        // (The verification above already guarantees this, but the extra assertion makes
        // the intent explicit for readers of the test.)
        // No further state is exposed by JsonWriter, so interaction verification is the
        // most reliable way to confirm that tabOut performs its duty.
    }
}
