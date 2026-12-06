// import com.cedarsoftware.util.MethodFilter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_isoDateFormat_Test {

    class SampleClass {

        String secret;
    }

//     class SampleClass {

        public String getValue() {
            return "x";
        }
    }

    /**
     * Helper class used in a few tests.
     */
//     class SampleClass {

        String secret;

        public String getValue() {
            return "x";
        }
    }

//     class SampleClass {

        String secret;
    }

//     class SampleClass {

        public String getValue() {
            return "x";
        }
    }

    /**
     * Returns the value of {@code getDateTimeFormat()} if present, otherwise tries a private field.
     */
//     private static String getDateTimeFormat(WriteOptions options) throws Exception {
//         try {
//             Method m = options.getClass().getMethod("getDateTimeFormat");
//             return (String) m.invoke(options);
//         } catch (NoSuchMethodException e) {
//             // fallback to private field named "dateTimeFormat"
//             Field f = options.getClass().getDeclaredField("dateTimeFormat");
//             f.setAccessible(true);
//             return (String) f.get(options);
//         }
//     }

    /**
     * Returns the value of {@code isPrettyPrint()} if present, otherwise a private boolean field.
     */
//     private static boolean isPrettyPrint(WriteOptions options) throws Exception {
//         try {
//             Method m = options.getClass().getMethod("isPrettyPrint");
//             return (boolean) m.invoke(options);
//         } catch (NoSuchMethodException e) {
//             Field f = options.getClass().getDeclaredField("prettyPrint");
//             f.setAccessible(true);
//             return (boolean) f.get(options);
//         }
//     }

    /**
     * Verify that {@code isoDateFormat()} returns the same builder instance,
     * enabling fluent usage.
     */
//     @Test
//     void isoDateFormatReturnsSameBuilderInstance() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         WriteOptionsBuilder returned = builder.isoDateFormat();
//         assertSame(builder, returned, "isoDateFormat() should return the same builder instance");
//     }

    /**
     * Verify that invoking {@code isoDateFormat()} does not throw an exception
     * and leaves the builder in a usable (mutable) state.
     */
//     @Test
//     void isoDateFormatCanBeCalledWithoutException() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         assertDoesNotThrow(builder::isoDateFormat, "Calling isoDateFormat() should not throw");
//         assertDoesNotThrow(() -> builder.prettyPrint(true).build(), "Builder should remain mutable after isoDateFormat()");
//     }

    /**
     * Returns the custom options map (key → value) if a getter exists, otherwise via private field.
     */
//     @SuppressWarnings("unchecked")
//     private static Map<String, Object> getCustomOptions(WriteOptions options) throws Exception {
//         try {
//             Method m = options.getClass().getMethod("getCustomOptions");
//             return (Map<String, Object>) m.invoke(options);
//         } catch (NoSuchMethodException e) {
//             Field f = options.getClass().getDeclaredField("customOptions");
//             f.setAccessible(true);
//             return (Map<String, Object>) f.get(options);
//         }
//     }

    /**
     * Returns the excluded fields map (Class → Set<String>)
     */
//     @SuppressWarnings("unchecked")
//     private static Map<Class<?>, Set<String>> getExcludedFields(WriteOptions options) throws Exception {
//         try {
//             Method m = options.getClass().getMethod("getExcludedFields");
//             return (Map<Class<?>, Set<String>>) m.invoke(options);
//         } catch (NoSuchMethodException e) {
//             Field f = options.getClass().getDeclaredField("excludedFields");
//             f.setAccessible(true);
//             return (Map<Class<?>, Set<String>>) f.get(options);
//         }
//     }

    /**
     * Returns the named method filters map (String → MethodFilter)
     */
//     @SuppressWarnings("unchecked")
//     private static Map<String, MethodFilter> getMethodFilters(WriteOptions options) throws Exception {
//         try {
//             Method m = options.getClass().getMethod("getMethodFilters");
//             return (Map<String, MethodFilter>) m.invoke(options);
//         } catch (NoSuchMethodException e) {
//             Field f = options.getClass().getDeclaredField("methodFilters");
//             f.setAccessible(true);
//             return (Map<String, MethodFilter>) f.get(options);
//         }
//     }

//     @Test
//     @DisplayName("isoDateFormat() sets the ISO date format on a fresh builder")
//     void isoDateFormatSetsIsoConstantOnFreshBuilder() throws Exception {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         builder.isoDateFormat();
//         WriteOptions options = builder.build();
//         String fmt = getDateTimeFormat(options);
//         assertEquals(WriteOptionsBuilder.ISO_DATE_FORMAT, fmt, "WriteOptions.getDateTimeFormat() must return the ISO date constant");
//     }

//     @Test
//     @DisplayName("isoDateFormat() overrides a previously set custom format")
//     void isoDateFormatOverridesCustomFormat() throws Exception {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         builder.dateTimeFormat("MM/dd/yyyy");
//         builder.isoDateFormat();
//         WriteOptions options = builder.build();
//         String fmt = getDateTimeFormat(options);
//         assertEquals(WriteOptionsBuilder.ISO_DATE_FORMAT, fmt, "ISO constant should replace any previously set format");
//     }

//     @Test
//     @DisplayName("isoDateFormat() is idempotent when called multiple times")
//     void isoDateFormatIdempotentMultipleCalls() throws Exception {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         WriteOptionsBuilder first = builder.isoDateFormat();
//         WriteOptionsBuilder second = builder.isoDateFormat();
//         assertSame(first, second, "Both calls must return the same builder instance");
//         WriteOptions options = builder.build();
//         String fmt = getDateTimeFormat(options);
//         assertEquals(WriteOptionsBuilder.ISO_DATE_FORMAT, fmt, "Date format should remain the ISO constant after repeated calls");
//     }

//     @Test
//     @DisplayName("isoDateFormat() preserves prettyPrint flag")
//     void isoDateFormatPreservesPrettyPrint() throws Exception {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder().prettyPrint(true).isoDateFormat();
//         WriteOptions options = builder.build();
//         assertTrue(isPrettyPrint(options), "prettyPrint flag must stay true after isoDateFormat()");
//         assertEquals(WriteOptionsBuilder.ISO_DATE_FORMAT, getDateTimeFormat(options), "Date format must be ISO");
//     }

//     @Test
//     @DisplayName("isoDateFormat() retains custom options added beforehand")
//     void isoDateFormatKeepsCustomOptions() throws Exception {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomOption("myKey", 123).isoDateFormat();
//         WriteOptions options = builder.build();
//         Map<String, Object> custom = getCustomOptions(options);
//         assertNotNull(custom, "Custom options map should not be null");
//         assertEquals(123, custom.get("myKey"), "Custom option added before isoDateFormat() must be present");
//         assertEquals(WriteOptionsBuilder.ISO_DATE_FORMAT, getDateTimeFormat(options));
//     }

//     @Test
//     @DisplayName("isoDateFormat() does not affect excluded fields configuration")
//     void isoDateFormatPreservesExcludedFields() throws Exception {
//         class SampleClass {
// 
//             String secret;
//         }
//         WriteOptionsBuilder builder = new WriteOptionsBuilder().addExcludedField(SampleClass.class, "secret").isoDateFormat();
//         WriteOptions options = builder.build();
//         Map<Class<?>, Set<String>> excluded = getExcludedFields(options);
//         assertNotNull(excluded, "Excluded fields map should not be null");
//         assertTrue(excluded.containsKey(SampleClass.class), "SampleClass should be present in excluded map");
//         assertTrue(excluded.get(SampleClass.class).contains("secret"), "The field 'secret' must remain excluded after isoDateFormat()");
//         assertEquals(WriteOptionsBuilder.ISO_DATE_FORMAT, getDateTimeFormat(options));
//     }

//     @Test
//     @DisplayName("isoDateFormat() keeps previously added named method filter")
//     void isoDateFormatKeepsNamedMethodFilter() throws Exception {
//         MethodFilter dummyFilter = (method, accessor) -> true;
//         class SampleClass {
// 
//             public String getValue() {
//                 return "x";
//             }
//         }
//         WriteOptionsBuilder builder = new WriteOptionsBuilder().addNamedMethodFilter("testFilter", SampleClass.class, "getValue").isoDateFormat();
//         WriteOptions options = builder.build();
//         Map<String, MethodFilter> filters = getMethodFilters(options);
//         assertNotNull(filters, "Method filters map should not be null");
//         assertTrue(filters.containsKey("testFilter"), "Named method filter added before isoDateFormat() must still be registered");
//         assertEquals(WriteOptionsBuilder.ISO_DATE_FORMAT, getDateTimeFormat(options));
//     }

//     @Test
//     @DisplayName("Calling isoDateFormat() on a null reference throws NullPointerException")
//     void isoDateFormatOnNullBuilderThrowsNPE() {
//         WriteOptionsBuilder builder = null;
//         assertThrows(NullPointerException.class, () -> builder.isoDateFormat(), "Invoking isoDateFormat() on a null builder should throw NullPointerException");
//     }
}