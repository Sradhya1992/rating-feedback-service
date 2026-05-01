package com.example.ratingfeedback.data;

import com.example.ratingfeedback.config.RatingSeedProperties;
import com.example.ratingfeedback.domain.ParticipantType;
import com.example.ratingfeedback.domain.Rating;
import com.example.ratingfeedback.repository.RatingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
public class RatingCsvSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(RatingCsvSeeder.class);
    private static final DateTimeFormatter CSV_TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final RatingRepository ratingRepository;
    private final RatingSeedProperties properties;
    private final ResourceLoader resourceLoader;

    public RatingCsvSeeder(RatingRepository ratingRepository, RatingSeedProperties properties,
                           ResourceLoader resourceLoader) {
        this.ratingRepository = ratingRepository;
        this.properties = properties;
        this.resourceLoader = resourceLoader;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        if (!properties.enabled()) {
            log.info("Rating CSV seed loading is disabled");
            return;
        }

        Resource resource = resourceLoader.getResource(properties.csvPath());
        if (!resource.exists()) {
            log.warn("Rating CSV seed file was not found at {}", properties.csvPath());
            return;
        }

        int inserted = 0;
        int skipped = 0;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(),
                StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (header == null) {
                log.warn("Rating CSV seed file is empty");
                return;
            }

            String line;
            while ((line = reader.readLine()) != null) {
                CsvRatingRow row = CsvRatingRow.parse(line);
                if (ratingRepository.existsBySourceRatingId(row.ratingId())) {
                    skipped++;
                    continue;
                }

                ratingRepository.save(new Rating(
                        row.ratingId(),
                        row.tripId(),
                        ParticipantType.RIDER,
                        row.riderId(),
                        ParticipantType.DRIVER,
                        row.driverId(),
                        row.score(),
                        row.feedback(),
                        row.createdAt()
                ));
                inserted++;
            }
        }

        log.info("Rating CSV seed completed from {}: inserted={}, skipped={}",
                properties.csvPath(), inserted, skipped);
    }

    private record CsvRatingRow(
            Long ratingId,
            Long tripId,
            Long riderId,
            Long driverId,
            Integer score,
            String feedback,
            Instant createdAt
    ) {

        static CsvRatingRow parse(String line) {
            List<String> columns = parseCsvLine(line);
            if (columns.size() != 7) {
                throw new IllegalArgumentException("Invalid ratings CSV row: " + line);
            }

            return new CsvRatingRow(
                    Long.valueOf(columns.get(0)),
                    Long.valueOf(columns.get(1)),
                    Long.valueOf(columns.get(2)),
                    Long.valueOf(columns.get(3)),
                    Integer.valueOf(columns.get(4)),
                    blankToNull(columns.get(5)),
                    LocalDateTime.parse(columns.get(6), CSV_TIMESTAMP).toInstant(ZoneOffset.UTC)
            );
        }

        private static List<String> parseCsvLine(String line) {
            List<String> columns = new ArrayList<>();
            StringBuilder current = new StringBuilder();
            boolean quoted = false;

            for (int i = 0; i < line.length(); i++) {
                char ch = line.charAt(i);
                if (ch == '"') {
                    if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        quoted = !quoted;
                    }
                } else if (ch == ',' && !quoted) {
                    columns.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(ch);
                }
            }
            columns.add(current.toString());
            return columns;
        }

        private static String blankToNull(String value) {
            return value == null || value.isBlank() ? null : value;
        }
    }
}
