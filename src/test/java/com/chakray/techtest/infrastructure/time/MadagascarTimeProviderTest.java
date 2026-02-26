package com.chakray.techtest.infrastructure.time;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class MadagascarTimeProviderTest {

    @Test
    void shouldFormatDateWithRequiredPattern() {
        Clock fixedClock = Clock.fixed(Instant.parse("2024-01-15T08:05:30Z"), ZoneOffset.UTC);
        MadagascarTimeProvider provider = new MadagascarTimeProvider(fixedClock, "Africa/Antananarivo");

        String createdAt = provider.nowFormatted();

        assertEquals("15-01-2024 11:05", createdAt);
    }

    @Test
    void shouldUseMadagascarTimezone() {
        Clock fixedClock = Clock.fixed(Instant.parse("2024-01-15T22:30:00Z"), ZoneOffset.UTC);
        MadagascarTimeProvider provider = new MadagascarTimeProvider(fixedClock, "Africa/Antananarivo");

        String createdAt = provider.nowFormatted();

        assertEquals("16-01-2024 01:30", createdAt);
    }
}
