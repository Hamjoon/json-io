package com.cedarsoftware.io;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonWriter_tabOut_Test {

    private ByteArrayOutputStream baos;
    private JsonWriter writer;

    @BeforeEach
    void setupBeforeEach() {
        baos = new ByteArrayOutputStream();
        writer = new JsonWriter(baos);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }

    private static Stream<Arguments> normalIndentProvider() {
        return Stream.of(
                Arguments.arguments("\t"),
                Arguments.arguments("    ")
        );
    }

    @Test
    void tabOutWritesNewline() throws IOException {
        writer.tabIn();
        writer.tabOut();
        writer.flush();
        String result = baos.toString(StandardCharsets.UTF_8.name());
        long newlineCount = result.chars().filter(ch -> ch == '\n').count();
        assertTrue(newlineCount >= 2,
                "Expected at least two newline characters after tabIn/tabOut, got: " + newlineCount);
    }

    @Test
    void tabOutWithoutPriorTabInDoesNotThrow() throws IOException {
        writer.tabOut();
        writer.flush();
        String result = baos.toString(StandardCharsets.UTF_8.name());
        assertTrue(result.contains("\n"),
                "Expected a newline character after calling tabOut() without prior tabIn()");
    }

    @Test
    void multipleTabOutCallsAreSafe() throws IOException {
        writer.tabIn();
        writer.tabOut();
        writer.tabOut();
        writer.tabOut();
        writer.flush();
        String result = baos.toString(StandardCharsets.UTF_8.name());
        long newlineCount = result.chars().filter(ch -> ch == '\n').count();
        assertTrue(newlineCount >= 4,
                "Expected at least four newline characters after multiple tabOut calls, got: " + newlineCount);
    }

    @ParameterizedTest(name = "tabOut writes configured indent \"{0}\"")
    @MethodSource("normalIndentProvider")
    void tabOutWritesConfiguredIndent(String indentString) throws Exception {
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter localWriter = new JsonWriter(baos2);

        // Adjust the indent string via reflection.
        Object writeOptions = localWriter.getWriteOptions();
        Field indentField = writeOptions.getClass().getDeclaredField("indent");
        indentField.setAccessible(true);
        indentField.set(writeOptions, indentString);

        localWriter.tabOut();
        localWriter.flush();

        String result = baos2.toString(StandardCharsets.UTF_8.name());

        // The result should end with the configured indent string (preceded by a newline).
        assertTrue(result.endsWith(indentString),
                "tabOut() should write the configured indent string at the end");
    }

    @Test
    void tabOutPropagatesIOExceptionFromUnderlyingWriter() throws Exception {
        Writer failingWriter = new Writer() {
            @Override
            public void write(char[] cbuf, int off, int len) throws IOException {
                throw new IOException("forced failure");
            }

            @Override public void flush() throws IOException {}
            @Override public void close() throws IOException {}
        };

        JsonWriter brokenWriter = new JsonWriter(new ByteArrayOutputStream());
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(brokenWriter, failingWriter);

        assertThrows(IOException.class,
                brokenWriter::tabOut,
                "tabOut() should propagate IOException from the underlying Writer");
    }

    @Test
    void tabOutWithNullWriterThrowsNullPointerException() throws Exception {
        JsonWriter nullWriter = new JsonWriter(new ByteArrayOutputStream());
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(nullWriter, null);

        assertThrows(NullPointerException.class,
                nullWriter::tabOut,
                "Calling tabOut() when the internal Writer is null should throw NPE");
    }

    @Test
    void tabOutAfterCloseThrowsIOException() throws IOException {
        writer.close();
        assertThrows(IOException.class,
                writer::tabOut,
                "Calling tabOut() after the JsonWriter has been closed should throw IOException");
    }
}