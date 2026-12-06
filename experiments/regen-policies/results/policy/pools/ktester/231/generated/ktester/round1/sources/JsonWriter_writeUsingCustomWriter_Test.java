import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import java.io.OutputStreamWriter;

@ExtendWith(MockitoExtension.class)
class JsonWriter_writeUsingCustomWriter_Test {

    private OutputStream outStream;

    // the Writer used by JsonWriter (wrapped around outStream)
    private Writer writer;

    // real instance (or spy) used in the tests
    private JsonWriter jsonWriter;

    /**
     * A JsonWriter that actually writes a JSON fragment using a custom writer.
     */
    class JsonWriterWithRealCustom extends JsonWriter {

        JsonWriterWithRealCustom(OutputStream out) {
            super(out);
        }

        @Override
        protected boolean writeCustom(Class<?> clazz, Object o, boolean showType, Writer output) throws IOException {
            // Very simple JSON representation – just the object's toString() quoted.
            output.write('\"' + o.toString() + '\"');
            return true;
        }
    }

    /**
     * A JsonWriter whose custom writer always declines to write.
     */
    class JsonWriterWithFalseCustom extends JsonWriter {

        JsonWriterWithFalseCustom(OutputStream out) {
            super(out);
        }

        @Override
        protected boolean writeCustom(Class<?> clazz, Object o, boolean showType, Writer output) {
            // deliberately do nothing and return false
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        outStream = new ByteArrayOutputStream();
        jsonWriter = new JsonWriter(outStream);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        jsonWriter.close();
        outStream.close();
    }

    @Test
    void writeUsingCustomWriter_NullObject_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> jsonWriter.writeUsingCustomWriter(null, true, new StringWriter()));
    }

    @Test
    void writeUsingCustomWriter_CustomWriterWritesJsonFragment_andReturnsTrue() throws Exception {
        JsonWriterWithRealCustom writer = new JsonWriterWithRealCustom(outStream);
        StringWriter sw = new StringWriter();
        boolean result = writer.writeUsingCustomWriter(new BigDecimal("123.45"), true, sw);
        assertTrue(result, "Custom writer should return true");
        assertEquals("\"123.45\"", sw.toString(), "The writer must contain the JSON fragment produced by the overridden writeCustom");
    }

    @Test
    void writeUsingCustomWriter_CustomWriterReturnsFalse_andLeavesOutputUnchanged() throws Exception {
        JsonWriterWithFalseCustom writer = new JsonWriterWithFalseCustom(outStream);
        StringWriter sw = new StringWriter();
        boolean result = writer.writeUsingCustomWriter(new HashSet<>(), false, sw);
        assertFalse(result, "Custom writer should return false");
        assertEquals("", sw.toString(), "Output must remain empty when custom writer returns false");
    }
}
