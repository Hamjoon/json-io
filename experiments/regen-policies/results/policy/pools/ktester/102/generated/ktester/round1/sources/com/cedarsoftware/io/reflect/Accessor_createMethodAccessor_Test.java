import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Accessor_createMethodAccessor_Test {

    static class MismatchSample {

        private String value;

        public int getIntValue() {
            return 42;
        }
    }

    /**
     * Edge case – method exists but is not public (should still be null because
     * publicLookup() only finds public methods).
     */
    static class PrivateGetter {

        private int number;

        PrivateGetter(int number) {
            this.number = number;
        }

        // package‑private (default) visibility
        int getNumber() {
            return number;
        }
    }

    /**
     * Simple POJO with a String field and matching getter.
     */
    static class Sample {

        private String value;

        private String name;

        public Sample(String value) {
            this.value = value;
        }

        public Sample(String name, String value) {
            this.name = name;
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public String getName() {
            return name;
        }
    }

    /**
     * POJO without any getter – used for “method not found” cases.
     */
    static class NoGetter {

        private int value;
    }

    /**
     * POJO with primitive field and matching primitive getter.
     */
    static class PrimitiveSample {

        private int count;

        public PrimitiveSample(int count) {
            this.count = count;
        }

        public int getCount() {
            return count;
        }

        // wrapper return – mismatched type
        public Integer getCountObject() {
            return count;
        }
    }

    /**
     * POJO with a static field but an instance getter.
     */
    static class StaticSample {

        public static final String STATIC_VALUE = "static";

        public String getStaticValue() {
            return STATIC_VALUE;
        }
    }

    /**
     * POJO with overloaded getters – one zero‑arg, one with a parameter.
     */
    static class OverloadSample {

        private String data;

        public OverloadSample(String data) {
            this.data = data;
        }

        public String getData() {
            return data;
        }

        public String getData(String prefix) {
            return prefix + data;
        }
    }

    /**
     * POJO that only defines a getter with a parameter (no zero‑arg version).
     */
    static class ParamOnlySample {

        private String data;

        public ParamOnlySample(String data) {
            this.data = data;
        }

        public String getData(String prefix) {
            return prefix + data;
        }
    }

    /**
     * POJO with a static getter – should be ignored by findVirtual.
     */
    static class StaticMethodSample {

        private String value;

        public StaticMethodSample(String value) {
            this.value = value;
        }

        public static String staticGetValue() {
            return "static";
        }

        public String getValue() {
            return value;
        }
    }

    /**
     * Data provider for the parameterised test – mirrors many JSON groups.
     */
    private static Stream<Arguments> provideSimpleCases() throws NoSuchFieldException {
        return Stream.of(Arguments.of("Successful accessor creation – Sample.value", Sample.class.getDeclaredField("value"), "getValue", "sampleValue", true), Arguments.of("Method not found – Sample.value / nonExistentMethod", Sample.class.getDeclaredField("value"), "nonExistentMethod", "sampleValue", false), Arguments.of("Non‑public method – Sample.value / privateGetValue", Sample.class.getDeclaredField("value"), "privateGetValue", "sampleValue", false), Arguments.of("Return type mismatch – Sample.value / getIntValue", Sample.class.getDeclaredField("value"), "getIntValue", "sampleValue", false), Arguments.of("Primitive type method accessor – PrimitiveSample.count", PrimitiveSample.class.getDeclaredField("count"), "getCount", "cnt", true), Arguments.of("Wrapper vs primitive mismatch – PrimitiveSample.count", PrimitiveSample.class.getDeclaredField("count"), "getCountObject", "cntObj", false), Arguments.of("Null unique field name – Sample.value", Sample.class.getDeclaredField("value"), "getValue", null, true), Arguments.of("Static field with instance method – StaticSample.STATIC_VALUE", StaticSample.class.getDeclaredField("STATIC_VALUE"), "getStaticValue", "staticVal", true), Arguments.of("Overloaded method selection – OverloadSample.data", OverloadSample.class.getDeclaredField("data"), "getData", "dataField", true), Arguments.of("Null method name – Sample.value", Sample.class.getDeclaredField("value"), null, "sampleValue", false), Arguments.of("Null field – null field argument", null, "getValue", "sampleValue", false), Arguments.of("Static method – Sample.value / staticGetValue", Sample.class.getDeclaredField("value"), "staticGetValue", "sampleValue", false), Arguments.of("Empty method name – Sample.value", Sample.class.getDeclaredField("value"), "", "sampleValue", false), Arguments.of("Method with parameters mismatch – ParamOnlySample.data", ParamOnlySample.class.getDeclaredField("data"), "getData", "dataField", false));
    }
}
