package telemetry;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AppTest {

    @Test
    void smoke() {
        assertEquals("telemetry-lab ready", App.greeting());
    }
}
