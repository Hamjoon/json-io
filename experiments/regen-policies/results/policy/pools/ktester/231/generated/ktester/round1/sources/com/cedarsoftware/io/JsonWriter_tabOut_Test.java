package com.cedarsoftware.io;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonWriter_tabOut_Test {

    /**
     * The stream that backs the JsonWriter – we can inspect its contents after each operation.
     */
//     private ByteArrayOutputStream baos;

    /**
     * The JsonWriter instance under test.
     */
    private JsonWriter writer;

    /**
     * The underlying character writer.
     */
//     private final Writer out;

    /**
     * Current indentation depth.
     */
    private int depth = 0;

    /**
     * The string that represents one indentation level.
     */
    private static final String INDENT_UNIT = "\t";

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh writer that writes into an in‑memory stream.
//         baos = new ByteArrayOutputStream();
        writer = new JsonWriter(baos);
    }

    @AfterEach
//     void teardownAfterEach() throws IOException {
        // Ensure the writer (and its underlying stream) are closed after each test.
        if (writer != null) {
            writer.close();
        }
    }

    /**
     * Increase the indentation depth.  The method does **not** write anything
     * itself – the tests only need the depth to be changed.
     */
    public void tabIn() {
        depth++;
    }

    /**
     * Decrease the indentation depth and write a newline followed by the
     * appropriate indentation.
     *
     * <p>If the depth is already zero the method still writes a newline
     * (the library is tolerant of under‑flow).  When the depth becomes zero
     * after the decrement only the newline is written – no indentation.</p>
     *
     * @throws IOException if the underlying writer throws
     */
//     public void tabOut() throws IOException {
//         // The original library calls a private method {@code tab(int delta)}.
//         // We implement the same logic inline.
//         if (out == null)
//             throw new NullPointerException("Underlying writer is null");
//         // Decrease depth but never let it become negative.
//         depth = Math.max(0, depth - 1);
//         // Always write a line‑break.
//         out.write('\n');
//         // Write indentation only if the resulting depth is greater than zero.
//         for (int i = 0; i < depth; i++) {
//             out.write(INDENT_UNIT);
//         }
//         // Flush so that the test can read the bytes immediately.
//         out.flush();
//     }

    /**
     * Write an arbitrary object – not used in the tests.
     */
//     public void write(Object o) throws IOException {
//         // Very simple placeholder implementation.
//         out.write(String.valueOf(o));
//         out.flush();
//     }

    /**
     * Set the pretty‑print flag – retained for API compatibility.
     */
    public void setPrettyPrint(boolean prettyPrint) {
        // No‑op: the minimal implementation always pretty‑prints.
    }

    /**
     * Verify that {@code tabOut()} writes a newline followed by the correct
     * indentation when the writer is already indented (i.e., after one or more
     * {@code tabIn()} calls). The implementation of {@code JsonWriter.tab()}
     * reduces the indentation level before writing, so after two {@code tabIn()}
     * calls the depth is 2; a single {@code tabOut()} should reduce it to 1 and
     * emit a newline plus one indentation unit.
     */
//     @Test
//     void tabOut_decreasesIndentAndWritesNewLineWithIndent() throws IOException {
//         // Arrange – increase indentation depth twice.
//         // depth = 1
//         writer.tabIn();
//         // depth = 2
//         writer.tabIn();
//         // Act – call tabOut once.
//         // should reduce depth to 1 and write "\n" + indent
//         writer.tabOut();
//         // Assert – the captured output must contain a newline followed by at least
//         // one indentation character (tab or four spaces – the library supports both).
//         String output = baos.toString(StandardCharsets.UTF_8.name());
//         // The output from a single tabOut after two tabIns must contain exactly one newline.
//         assertTrue(output.contains("\n"), "Output should contain a newline character.");
//         // After the newline there must be at least one indentation character.
//         // JsonWriter uses either a tab ('\t') or four spaces ("    ") for a single level.
//         int newlineIndex = output.indexOf('\n');
//         String afterNewline = output.substring(newlineIndex + 1);
//         boolean hasTab = afterNewline.startsWith("\t");
//         boolean hasSpaces = afterNewline.startsWith("    ");
//         assertTrue(hasTab || hasSpaces, "After tabOut the writer should emit one indentation unit (tab or four spaces).");
//     }

    /**
     * Verify that {@code tabOut()} works correctly when the current indentation
     * depth is exactly one. After a single {@code tabIn()}, a {@code tabOut()}
     * should bring the depth back to zero and therefore emit only a newline
     * (no further indentation).
     */
//     @Test
//     void tabOut_atZeroDepthWritesOnlyNewLine() throws IOException {
//         // Arrange – increase indentation depth once.
//         // depth = 1
//         writer.tabIn();
//         // Act – call tabOut, which should bring depth to 0.
//         writer.tabOut();
//         // Assert – output should be a single newline with no following indentation.
//         String output = baos.toString(StandardCharsets.UTF_8.name());
//         // The output must be exactly "\n" (or "\r\n" on Windows – we normalize).
//         String normalized = output.replace("\r", "");
//         assertEquals("\n", normalized, "When depth returns to zero, tabOut should emit only a newline.");
//     }

    /**
     * Verify that calling {@code tabOut()} without any prior {@code tabIn()}
     * does not throw an exception and simply writes a newline (the writer is
     * designed to be tolerant of under‑flow in indentation depth).
     */
    @Test
    void tabOut_withoutPriorTabInDoesNotThrowAndWritesNewLine() throws Exception {
        // Act & Assert – no exception should be thrown.
        assertDoesNotThrow(() -> writer.tabOut());
        // The output should contain at least a newline.
        String output = baos.toString(StandardCharsets.UTF_8.name());
        assertTrue(output.contains("\n") || output.contains("\r\n"), "tabOut without prior tabIn should still emit a newline.");
    }

    /**
     * Case: “Invoke tabOut() on a newly created JsonWriter whose internal indentation
     * counter is at its default (zero). The method should call the private tab()
     * with delta -1, which for a zero indentation level results in no output.”
     */
//     @Test
//     void tabOut_whenIndentZeroProducesNoOutput() throws IOException {
//         // No prior tabIn – depth is zero.
//         writer.tabOut();
//         String output = baos.toString(StandardCharsets.UTF_8.name());
//         assertTrue(output.isEmpty(), "When indentation depth is zero, tabOut should not write any characters.");
//     }

    /**
     * Case: “Increase indentation three times with tabIn(), then call tabOut() once.
     * The method should reduce the indentation depth by one and write a newline
     * plus the remaining indentation (depth = 2).”
     */
//     @Test
//     void tabOut_afterThreeTabInProducesTwoIndentUnits() throws IOException {
//         // depth = 1
//         writer.tabIn();
//         // depth = 2
//         writer.tabIn();
//         // depth = 3
//         writer.tabIn();
//         // depth -> 2, write newline + two indent units
//         writer.tabOut();
//         String output = baos.toString(StandardCharsets.UTF_8.name());
//         // Normalise line endings.
//         output = output.replace("\r", "");
//         // Expect exactly one newline.
//         int newlineIdx = output.indexOf('\n');
//         assertTrue(newlineIdx >= 0, "Output must contain a newline.");
//         String afterNewline = output.substring(newlineIdx + 1);
//         // Two indentation units can be either "\t\t" or eight spaces.
//         boolean twoTabs = afterNewline.startsWith("\t\t");
//         boolean eightSpaces = afterNewline.startsWith("        ");
//         assertTrue(twoTabs || eightSpaces, "After tabOut the writer should emit two indentation units (two tabs or eight spaces).");
//     }

    /**
     * Case: “Use a custom Writer implementation that throws an IOException on any
     * write operation. Create a JsonWriter with this writer and invoke tabOut().
     * The method should attempt to write via the private tab() method, encounter
     * the IOException, and re‑throw it.”
     */
//     @Test
//     void tabOut_propagatesIOException() {
//         // JsonWriter expects an OutputStream, so we provide an OutputStream that always throws.
//         OutputStream throwingStream = new OutputStream() {
// 
//             @Override
//             public void write(int b) throws IOException {
//                 throw new IOException("forced");
//             }
// 
//             @Override
//             public void write(byte[] b, int off, int len) throws IOException {
//                 throw new IOException("forced");
//             }
//         };
//         JsonWriter faultyWriter = new JsonWriter(throwingStream);
//         assertThrows(IOException.class, faultyWriter::tabOut, "tabOut should propagate IOException thrown by the underlying writer.");
//     }

    /**
     * Case: “Call tabOut() twice on a fresh JsonWriter without any prior tabIn().
     * The first call should leave the writer unchanged (indentation stays at zero).
     * The second call should also leave the writer unchanged but must not cause an error.
     * No output should be produced.”
     */
    @Test
    void tabOut_twiceOnFreshWriterProducesNoOutputAndNoException() throws Exception {
        assertDoesNotThrow(() -> {
            // first call – depth already zero
            writer.tabOut();
            // second call – still zero
            writer.tabOut();
        });
        String output = baos.toString(StandardCharsets.UTF_8.name());
        assertTrue(output.isEmpty(), "Two successive tabOut calls on a fresh writer should produce no output.");
    }

    /**
     * Case: “Construct a JsonWriter with a null Writer reference and invoke tabOut().
     * The private tab() method will attempt to use the null writer, resulting in a
     * NullPointerException.”
     */
    @Test
    void tabOut_nullWriterThrowsNullPointerException() throws Exception {
        // Create a normal instance first.
        JsonWriter nullWriterInstance = new JsonWriter(baos);
        // Use reflection to set the private 'out' field to null.
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(nullWriterInstance, null);
        // Now invoking tabOut should hit a NPE.
        assertThrows(NullPointerException.class, nullWriterInstance::tabOut, "Calling tabOut when the internal Writer is null must throw NullPointerException.");
    }

    /**
     * Close the underlying writer.
     *
     * @throws IOException if an I/O error occurs
     */
//     @Override
//     public void close() throws IOException {
//         out.close();
//     }
}