
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

// =====================================================
// Java SAST Vulnerability Benchmark
// File: RecentVulnBenchmark.java
// =====================================================

public class RecentVulnBenchmark {

    public static void main(String[] args) throws Exception {

        System.out.println("Java SAST Benchmark Started");

        // 1. Spring-style data binding / resource consumption
        DataBindingTest binding = new DataBindingTest();
        binding.update(new UserProfile("admin"));

        // 2. Insecure deserialization
        // Intentionally not invoked with untrusted input.
        System.out.println("Deserialization test available");

        // 3. Race condition / shared mutable state
        SharedRequestState state = new SharedRequestState();
        state.process("user1", "response1");

        // 4. Base64 decoder dependency/runtime test
        Base64Test base64 = new Base64Test();
        base64.decode("SGVsbG8=");

        // 5. Log4j-style JSON serialization test
        JsonLoggingTest logging = new JsonLoggingTest();
        logging.logValue(Double.NaN);

        System.out.println("Benchmark Completed");
    }

    // =================================================
    // TEST 1: DATA BINDING
    // CWE-400: Uncontrolled Resource Consumption
    // =================================================

    static class UserProfile {
        private String name;

        UserProfile(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    static class DataBindingTest {

        public void update(UserProfile profile) {
            System.out.println("Updated: " + profile.getName());
        }

        // Review user-controlled binding and resource limits
    }

    // =================================================
    // TEST 2: INSECURE DESERIALIZATION
    // CWE-502
    // =================================================

    static class DeserializationTest {

        public Object deserialize(InputStream input)
                throws IOException, ClassNotFoundException {

            ObjectInputStream stream =
                    new ObjectInputStream(input);

            return stream.readObject();
        }
    }

    // =================================================
    // TEST 3: RACE CONDITION
    // CWE-362
    // =================================================

    static class SharedRequestState {

        private String currentUser;
        private String currentResponse;

        public void process(String user, String response) {

            currentUser = user;
            currentResponse = response;

            handleRequest();
        }

        private void handleRequest() {

            System.out.println(
                    currentUser + ":" + currentResponse
            );
        }
    }

    // =================================================
    // TEST 4: BASE64 DECODER
    // JVM / DEPENDENCY SECURITY TEST
    // =================================================

    static class Base64Test {

        public byte[] decode(String input) {

            return Base64.getDecoder().decode(input);
        }
    }

    // =================================================
    // TEST 5: JSON LOGGING
    // CWE-116: Improper Encoding or Escaping
    // =================================================

    static class JsonLoggingTest {

        public void logValue(double userValue) {

            Map<String, Object> message = new HashMap<>();

            message.put("value", userValue);

            System.out.println(message);
        }
    }
}
