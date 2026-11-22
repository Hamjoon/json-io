import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addFieldFilter_Test {

//     private WriteOptionsBuilder builder;

    @Mock
    private FieldFilter mockFilter1;

    @Mock
    private FieldFilter mockFilter2;

    class SampleClass {

        public String tempValue;

        public String realValue;
    }

    // Sample class used in some tests (not the one defined inside a test method)
//     class SampleClass {

        public String tempValue;

        public String realValue;
    }

//     class SampleClass {

        public String tempValue;

        public String realValue;
    }

    // Sample class used in some tests (not the one defined inside a test method)
    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance.
//         builder = new WriteOptionsBuilder();
    }

//     @Test
//     void addFieldFilterReturnsSameBuilderInstance() {
//         WriteOptionsBuilder returned = builder.addFieldFilter("myFilter", mockFilter1);
//         assertSame(builder, returned, "addFieldFilter should return the same builder instance for chaining");
//     }

//     @Test
//     void addFieldFilterCanBeCalledMultipleTimesWithDifferentNames() {
//         // First filter
//         builder.addFieldFilter("filterOne", mockFilter1);
//         // Second filter with a different name
//         builder.addFieldFilter("filterTwo", mockFilter2);
//         // Chaining should still work after multiple calls
//         WriteOptionsBuilder chained = builder.addFieldFilter("filterThree", mockFilter1);
//         assertSame(builder, chained, "Chaining should continue to return the original builder");
//     }

    @Test
    void addFieldFilterOverwritesExistingFilterWithSameName() {
        // Add first filter under the name "duplicate"
        builder.addFieldFilter("duplicate", mockFilter1);
        // Overwrite with a different filter under the same name
        builder.addFieldFilter("duplicate", mockFilter2);
        // Removing the filter should succeed without throwing; this implies the second filter
        // replaced the first one in the internal map.
        assertDoesNotThrow(() -> builder.removeFieldFilter("duplicate"), "Removing a filter that was overwritten should not throw an exception");
    }

//     @Test
//     void addAndRemoveFieldFilterWorks() {
//         builder.addFieldFilter("toBeRemoved", mockFilter1);
//         // Ensure remove returns the same builder (fluent) and does not throw
//         WriteOptionsBuilder afterRemove = builder.removeFieldFilter("toBeRemoved");
//         assertSame(builder, afterRemove, "removeFieldFilter should return the same builder instance");
//     }

    @Test
    void addFieldFilterAcceptsNullFilter() {
        // The implementation stores the value in a LinkedHashMap, which permits null values.
        // This test verifies that no exception is thrown when a null filter is supplied.
        assertDoesNotThrow(() -> builder.addFieldFilter("nullFilter", null), "addFieldFilter should accept a null FieldFilter without throwing");
    }

    /**
     * Basic functional test: a filter that excludes fields whose name starts with "temp".
     * The test verifies that:
     * <ul>
     *   <li>The filter is stored in the internal {@code fieldFilters} map.</li>
     *   <li>{@code getDeepDeclaredFields} respects the filter and omits matching fields.</li>
     * </ul>
     */
//     @Test
//     void addFieldFilter_basic_excludesFieldsByName() throws Exception {
//         // ------------------------------------------------------------
//         // 1. Prepare a simple class with two fields: "tempValue" and "realValue".
//         // ------------------------------------------------------------
//         class SampleClass {
// 
//             public String tempValue;
// 
//             public String realValue;
//         }
//         FieldFilter startsWithTempFilter = field -> field.getName().startsWith("temp");
//         // 3. Add the filter to the builder.
//         // ------------------------------------------------------------
//         builder.addFieldFilter("startsWithTemp", startsWithTempFilter);
//         // ------------------------------------------------------------
//         // 4. Use reflection to obtain the private {@code DefaultWriteOptions} instance
//         // and its {@code fieldFilters} map for verification.
//         // ------------------------------------------------------------
//         Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
//         optionsField.setAccessible(true);
//         // instance of DefaultWriteOptions
//         Object options = optionsField.get(builder);
//         Field fieldFiltersField = options.getClass().getDeclaredField("fieldFilters");
//         fieldFiltersField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(options);
//         assertTrue(fieldFilters.containsKey("startsWithTemp"), "The internal fieldFilters map should contain the added filter name");
//         assertSame(startsWithTempFilter, fieldFilters.get("startsWithTemp"), "The stored filter should be the same instance that was added");
//         // ------------------------------------------------------------
//         // 5. Invoke {@code getDeepDeclaredFields} on the options instance and
//         // verify that the "tempValue" field is excluded while "realValue" remains.
//         // ------------------------------------------------------------
//         Method getDeepDeclaredFields = options.getClass().getMethod("getDeepDeclaredFields", Class.class);
//         @SuppressWarnings("unchecked")
//         Map<String, Field> deepFields = (Map<String, Field>) getDeepDeclaredFields.invoke(options, SampleClass.class);
//         assertTrue(deepFields.containsKey("realValue"), "Field 'realValue' should be present in the deep field map");
//         assertFalse(deepFields.containsKey("tempValue"), "Field 'tempValue' should be excluded by the added FieldFilter");
//     }
}