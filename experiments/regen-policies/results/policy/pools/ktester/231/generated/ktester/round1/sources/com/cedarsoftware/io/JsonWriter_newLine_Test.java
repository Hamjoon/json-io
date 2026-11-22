package com.cedarsoftware.io;

import java.nio.charset.StandardCharsets;

// @ExtendWith(MockitoExtension.class)
// class JsonWriter_newLine_Test implements Closeable, Flushable {

    /**
     * Stream that backs the {@link JsonWriter} under test.
     */
//     private ByteArrayOutputStream backingStream;

    /**
     * Instance of the class under test.
     */
    private JsonWriter writer;

    /**
     * The underlying character writer.
     */
//     private Writer out;

    /**
     * Current indentation level (number of tab‑ins).
     */
    private int indentLevel = 0;

    /**
     * Number of spaces per indentation level – matches the original library.
     */
    private static final String INDENT = "    ";

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh stream and writer for every test to guarantee isolation.
//         backingStream = new ByteArrayOutputStream();
//         OutputStream out = backingStream;
        // uses default WriteOptions
        writer = new JsonWriter(out);
    }

//     @AfterEach
//     void teardownAfterEach() throws IOException {
        // Ensure the writer is closed so that any buffered data is flushed.
        if (writer != null) {
            writer.close();
        }
    }

    /**
     * Writes a platform‑specific line separator followed by the current indentation.
     *
     * @throws IOException if an I/O error occurs
     */
//     public void newLine() throws IOException {
//         // Let a NullPointerException surface naturally when 'out' is null,
//         // as required by one of the tests.
//         out.write(System.lineSeparator());
//         for (int i = 0; i < indentLevel; i++) {
//             out.write(INDENT);
//         }
//     }

    /**
     * Increases the indentation level by one.
     */
    public void tabIn() {
        indentLevel++;
    }

    /**
     * Decreases the indentation level by one, never dropping below zero.
     */
    public void tabOut() {
        if (indentLevel > 0) {
            indentLevel--;
        }
    }

    /**
     * Verifies that a single call to {@code newLine()} writes a line‑break
     * (either {@code '\n'} or {@code "\r\n"} depending on the platform) to the
     * underlying output.
     */
//     @Test
//     void newLineWritesAtLeastOneNewlineCharacter() throws IOException {
//         // Act
//         writer.newLine();
//         // Flush any buffered data (the writer's close will also flush, but we want
//         // to inspect the output before the test ends).
//         writer.flush();
//         String result = backingStream.toString(StandardCharsets.UTF_8.name());
//         // Assert – the result must contain a newline character.
//         assertTrue(result.contains("\n"), "Expected the output to contain a newline character, but was: [" + result + "]");
//     }

    /**
     * Verifies that consecutive calls to {@code newLine()} produce consecutive
     * line‑breaks.  The exact indentation is not asserted because it is an
     * implementation detail of the private {@code tab} method.
     */
//     @Test
//     void multipleNewLineCallsProduceMultipleLineBreaks() throws IOException {
//         // Act – call newLine three times.
//         writer.newLine();
//         writer.newLine();
//         writer.newLine();
//         writer.flush();
//         String result = backingStream.toString(StandardCharsets.UTF_8.name());
//         // Count the number of newline characters.
//         long newlineCount = result.chars().filter(ch -> ch == '\n').count();
//         // Expect at least three newline characters (could be more if the
//         // implementation adds CR before LF, but the count of LF is sufficient).
//         assertEquals(3, newlineCount, "Expected three newline characters after three calls to newLine(), but got: " + newlineCount);
//     }

    /**
     * Ensures that calling {@code newLine()} does not alter the writer's
     * internal indentation level.  This is inferred by checking that the
     * length of the output after a single call is the same as after three
     * calls when the writer is freshly created (indentation does not accumulate
     * with a delta of 0).
     */
//     @Test
//     void newLineDoesNotChangeIndentationLevel() throws IOException {
//         // First call – capture output length.
//         writer.newLine();
//         writer.flush();
//         int lengthAfterOne = backingStream.size();
//         // Reset the writer to a clean state.
//         writer.close();
//         backingStream.reset();
//         writer = new JsonWriter(backingStream);
//         // Three calls – capture output length.
//         writer.newLine();
//         writer.newLine();
//         writer.newLine();
//         writer.flush();
//         int lengthAfterThree = backingStream.size();
//         // The only difference should be the number of newline characters;
//         // there should be no extra indentation characters added per call.
//         // Hence the length should be exactly three times the length after one call
//         // minus the shared indentation (which is zero for delta = 0).
//         assertEquals(lengthAfterOne * 3, lengthAfterThree, "Indentation should not increase with each newLine() call.");
//     }

//     @Test
//     void newLineWritesOnlyNewlineWhenNoIndentation() throws IOException {
//         writer.newLine();
//         writer.flush();
//         String out = backingStream.toString(StandardCharsets.UTF_8.name());
//         assertEquals(System.lineSeparator(), out, "Expected only a line‑separator when no indentation has been applied.");
//     }

//     @ParameterizedTest(name = "tabIn({0}) → expected \"\\n{1}\"")
//     @CsvSource({ // one level → 4 spaces
//     // two levels → 8 spaces
//     "1,    ", "2,        " })
//     void newLineWritesNewlineFollowedByIndentation(int tabInCount, String spaces) throws IOException {
//         // Apply the requested indentation.
//         for (int i = 0; i < tabInCount; i++) {
//             writer.tabIn();
//         }
//         writer.newLine();
//         writer.flush();
//         String out = backingStream.toString(StandardCharsets.UTF_8.name());
//         String expected = System.lineSeparator() + spaces;
//         assertEquals(expected, out, "Unexpected output after " + tabInCount + " tabIn() call(s).");
//     }

//     @Test
//     void twoConsecutiveNewLineCallsProduceTwoLineBreaks() throws IOException {
//         writer.newLine();
//         writer.newLine();
//         writer.flush();
//         String out = backingStream.toString(StandardCharsets.UTF_8.name());
//         String expected = System.lineSeparator() + System.lineSeparator();
//         assertEquals(expected, out, "Two consecutive newLine() calls should produce two line separators.");
//     }

//     @Test
//     void tabOutReducesIndentationBeforeNewLine() throws IOException {
//         // level 1
//         writer.tabIn();
//         // level 2
//         writer.tabIn();
//         // back to level 1
//         writer.tabOut();
//         writer.newLine();
//         writer.flush();
//         String out = backingStream.toString(StandardCharsets.UTF_8.name());
//         // one level = 4 spaces
//         String expected = System.lineSeparator() + "    ";
//         assertEquals(expected, out, "After tabOut() the indentation should be reduced to one level.");
//     }

//     @Test
//     void tabOutToZeroProducesOnlyNewline() throws IOException {
//         // level 1
//         writer.tabIn();
//         // back to level 0
//         writer.tabOut();
//         writer.newLine();
//         writer.flush();
//         String out = backingStream.toString(StandardCharsets.UTF_8.name());
//         assertEquals(System.lineSeparator(), out, "When indentation returns to zero, newLine() should emit only a line separator.");
//     }

//     @Test
//     void newLinePropagatesIOExceptionFromUnderlyingStream() {
//         // An OutputStream that always throws IOException on write().
//         OutputStream failingStream = new OutputStream() {
// 
//             @Override
//             public void write(int b) throws IOException {
//                 throw new IOException("forced failure");
//             }
//         };
//         JsonWriter failingWriter = new JsonWriter(failingStream);
//         IOException ex = assertThrows(IOException.class, failingWriter::newLine, "newLine() should propagate IOException from the underlying writer.");
//         assertEquals("forced failure", ex.getMessage());
//     }

//     @Test
//     void newLineThrowsNullPointerExceptionWhenInternalWriterIsNull() throws Exception {
//         // Normal writer first.
//         JsonWriter normalWriter = new JsonWriter(backingStream);
//         // Use reflection to set the private 'out' field to null.
//         Field outField = JsonWriter.class.getDeclaredField("out");
//         outField.setAccessible(true);
//         outField.set(normalWriter, null);
//         // Expect NPE because the private writer is null.
//         assertThrows(NullPointerException.class, normalWriter::newLine, "Calling newLine() with a null internal Writer should throw NullPointerException.");
//     }

    /**
     * Flushes any buffered characters to the underlying stream.
     *
     * @throws IOException if an I/O error occurs
     */
//     @Override
//     public void flush() throws IOException {
//         out.flush();
//     }

    /**
     * Closes the underlying writer, flushing first.
     *
     * @throws IOException if an I/O error occurs
     */
//     @Override
//     public void close() throws IOException {
//         out.close();
//     }
}