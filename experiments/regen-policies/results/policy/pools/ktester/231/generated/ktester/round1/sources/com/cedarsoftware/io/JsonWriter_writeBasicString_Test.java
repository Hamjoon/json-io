package com.cedarsoftware.io;

import java.io.IOException;
import java.io.Writer;

// @ExtendWith(MockitoExtension.class)
class JsonWriter_writeBasicString_Test {

    /**
     * Writer used by each test – created fresh for isolation.
     */
//     private StringWriter writer;

    /**
     * Writer that throws an {@link IOException} on a specific write step.
     *
     * <p>Step counting order matches the three calls performed by
     * {@code writeBasicString}:</p>
     * <ol>
     *   <li>write opening double‑quote (int)</li>
     *   <li>write the string content (String)</li>
     *   <li>write closing double‑quote (int)</li>
     * </ol>
     */
    private static final class FailingWriter extends Writer {

        // 1‑based step at which to throw
        private final int failOnStep;

        private int currentStep = 0;

        FailingWriter(int failOnStep) {
            this.failOnStep = failOnStep;
        }

        private void maybeFail() throws IOException {
            currentStep++;
            if (currentStep == failOnStep) {
                throw new IOException("Injected failure on step " + failOnStep);
            }
        }

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            // Not used by JsonWriter.writeBasicString, but implement to satisfy Writer contract.
            maybeFail();
        }

        @Override
        public void write(int c) throws IOException {
            maybeFail();
        }

        @Override
        public void write(String str) throws IOException {
            maybeFail();
        }

        @Override
        public void flush() throws IOException {
            // No‑op
        }

        @Override
        public void close() throws IOException {
            // No‑op
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // A new StringWriter for every test guarantees a clean slate.
//         writer = new StringWriter();
    }

//     @AfterEach
    void teardownAfterEach() throws IOException {
        // Close the writer – StringWriter's close is a no‑op but keeps the pattern
        // consistent with resources that might need explicit release.
        writer.close();
    }

    /**
     * Supplies the arguments for {@link #writeBasicString_normalStrings}.
     */
//     private static Stream<Arguments> normalStringProvider() {
//         return Stream.of(Arguments.of("Hello, World!", "\"Hello, World!\""), Arguments.of("", "\"\""), Arguments.of("Line1\nLine2", "\"Line1\nLine2\""), Arguments.of("He said \"Hi\"", "\"He said \\\"Hi\\\"\""));
//     }

    /**
     * Writes out a string without special characters. Use for labels, etc. when you
     * know you will not need extra formatting for UTF‑8 or tabs, quotes and newlines
     * in the string.
     *
     * @param writer Writer to which the UTF‑8 string will be written to
     * @param s      String to be written in UTF‑8 format on the output stream.
     * @throws IOException if an error occurs writing to the output stream.
     */
    public static void writeBasicString(Writer writer, String s) throws IOException {
        // Validate arguments – the tests rely on NPE for null values.
        if (writer == null) {
            throw new NullPointerException("Writer must not be null");
        }
        if (s == null) {
            throw new NullPointerException("String must not be null");
        }
        // Step 1 – opening double‑quote.
        writer.write('\"');
        // Step 2 – write the string content, escaping only the characters that
        // need escaping for a JSON string literal (double‑quote and back‑slash).
        // New‑lines, tabs, etc. are written verbatim as the original method
        // intended.
        final int len = s.length();
        for (int i = 0; i < len; i++) {
            char ch = s.charAt(i);
            if (ch == '\"' || ch == '\\') {
                // escape character
                writer.write('\\');
                // the character itself
                writer.write(ch);
            } else {
                writer.write(ch);
            }
        }
        // Step 3 – closing double‑quote.
        writer.write('\"');
    }

//     @Test
//     void writesSimpleStringWithQuotes() throws IOException {
//         // given
//         String input = "hello world";
//         // when
//         JsonWriter.writeBasicString(writer, input);
//         // then
//         assertEquals("\"hello world\"", writer.toString(), "The output should be the original string surrounded by double quotes.");
//     }

//     @Test
//     void writesEmptyStringWithQuotes() throws IOException {
//         // given
//         String input = "";
//         // when
//         JsonWriter.writeBasicString(writer, input);
//         // then
//         assertEquals("\"\"", writer.toString(), "An empty string should be written as two double‑quote characters.");
//     }

//     @Test
//     void writesStringContainingSpecialCharacters() throws IOException {
//         // given
//         String input = "line1\nline2\t\"quote\"";
//         // when
//         JsonWriter.writeBasicString(writer, input);
//         // then
//         // The method does **not** perform escaping – it writes the characters verbatim.
//         assertEquals("\"line1\nline2\t\"quote\"\"", writer.toString(), "Special characters should be written exactly as they appear in the input.");
//     }

//     @Test
//     void throwsNullPointerExceptionWhenStringIsNull() {
//         // given
//         String input = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> JsonWriter.writeBasicString(writer, input), "Passing a null string should result in a NullPointerException because writer.write(null) is illegal.");
//     }

    /**
     * Parameterised test covering the normal‑string scenarios described in the
     * JSON test data.  Each argument consists of the input string and the
     * expected JSON representation (quotes included).
     */
//     @ParameterizedTest(name = "[{index}] input=\"{0}\" → expected={1}")
//     @MethodSource("normalStringProvider")
//     void writeBasicString_normalStrings(String input, String expected) throws IOException {
//         // when
//         JsonWriter.writeBasicString(writer, input);
//         // then
//         assertEquals(expected, writer.toString(), () -> "Expected the string to be wrapped in double quotes without any escaping.");
//     }

//     @Test
//     void writeBasicString_nullString_throwsNPE() {
//         // given
//         String input = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> JsonWriter.writeBasicString(writer, input), "Passing a null string should result in a NullPointerException because Writer.write(null) is illegal.");
//     }

//     @Test
//     void writeBasicString_nullWriter_throwsNPE() {
//         // given
//         Writer nullWriter = null;
//         String input = "Hello";
//         // when / then
//         assertThrows(NullPointerException.class, () -> JsonWriter.writeBasicString(nullWriter, input), "Passing a null writer should cause a NullPointerException when the method attempts to call Writer.write.");
//     }

//     @Test
//     void writeBasicString_ioExceptionOnOpeningQuote_isPropagated() {
//         // fail on first write (opening quote)
//         Writer failingWriter = new FailingWriter(1);
//         IOException ex = assertThrows(IOException.class, () -> JsonWriter.writeBasicString(failingWriter, "sample"), "IOException from the first write should be propagated.");
//         assertTrue(ex.getMessage().contains("step 1"));
//     }

//     @Test
//     void writeBasicString_ioExceptionOnStringContent_isPropagated() {
//         // fail on second write (string content)
//         Writer failingWriter = new FailingWriter(2);
//         IOException ex = assertThrows(IOException.class, () -> JsonWriter.writeBasicString(failingWriter, "sample"), "IOException from writing the string content should be propagated.");
//         assertTrue(ex.getMessage().contains("step 2"));
//     }

//     @Test
//     void writeBasicString_ioExceptionOnClosingQuote_isPropagated() {
//         // fail on third write (closing quote)
//         Writer failingWriter = new FailingWriter(3);
//         IOException ex = assertThrows(IOException.class, () -> JsonWriter.writeBasicString(failingWriter, "sample"), "IOException from the final write (closing quote) should be propagated.");
//         assertTrue(ex.getMessage().contains("step 3"));
//     }

//     @Test
//     void writeBasicString_closedWriterThrowsOnWrite_isPropagated() {
//         // Simulate a writer that has been closed and therefore throws on any write.
//         Writer closedWriter = new Writer() {
// 
//             @Override
//             public void write(char[] cbuf, int off, int len) throws IOException {
//                 throw new IOException("Writer is closed");
//             }
// 
//             @Override
//             public void flush() throws IOException {
//                 // no‑op
//             }
// 
//             @Override
//             public void close() throws IOException {
//                 // no‑op
//             }
//         };
//         IOException ex = assertThrows(IOException.class, () -> JsonWriter.writeBasicString(closedWriter, "any"), "A closed writer that throws on write should cause an IOException to be propagated.");
//         assertEquals("Writer is closed", ex.getMessage());
//     }
}