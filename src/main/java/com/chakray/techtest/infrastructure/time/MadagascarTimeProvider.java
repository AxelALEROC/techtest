package com.chakray.techtest.infrastructure.time;

import com.chakray.techtest.application.service.TimeProvider;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.zone.ZoneRulesException;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class MadagascarTimeProvider implements TimeProvider {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    private static final String REQUESTED_MADAGASCAR_ZONE = "Africa/Antananarivo";
    private static final String JDK_MADAGASCAR_ZONE = "Indian/Antananarivo";

    private final Clock clock;

    @Autowired
    public MadagascarTimeProvider(@Value("${app.timezone:Africa/Antananarivo}") String timezone) {
        this(Clock.system(resolveZoneId(timezone)));
    }

    MadagascarTimeProvider(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    MadagascarTimeProvider(Clock clock, String timezone) {
        this(Objects.requireNonNull(clock, "clock must not be null")
                .withZone(resolveZoneId(timezone)));
    }

    @Override
    public String nowFormatted() {
        return LocalDateTime.now(clock).format(FORMATTER);
    }

    private static ZoneId resolveZoneId(String timezone) {
        String value = Objects.requireNonNull(timezone, "timezone must not be null");
        try {
            return ZoneId.of(value);
        } catch (ZoneRulesException ex) {
            if (REQUESTED_MADAGASCAR_ZONE.equals(value)) {
                // Some JDK tzdb versions do not expose "Africa/Antananarivo", but
                // "Indian/Antananarivo" resolves to Antananarivo (Madagascar) and preserves the required timezone behavior.
                return ZoneId.of(JDK_MADAGASCAR_ZONE);
            }
            throw ex;
        }
    }
}
