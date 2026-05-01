package com.example.ratingfeedback;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "services.trip-service.mock-completed-trips=true")
class RatingFeedbackApplicationTests {

    @Test
    void contextLoads() {
    }
}
