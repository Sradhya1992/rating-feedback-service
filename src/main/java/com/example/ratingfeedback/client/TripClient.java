package com.example.ratingfeedback.client;

import com.example.ratingfeedback.domain.TripStatus;
import com.example.ratingfeedback.dto.TripLookupResponse;
import com.example.ratingfeedback.config.CorrelationIdFilter;
import com.example.ratingfeedback.exception.ResourceNotFoundException;
import com.example.ratingfeedback.exception.TripNotRateableException;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class TripClient {

    private final RestClient restClient;
    private final String tripServiceBaseUrl;
    private final boolean mockCompletedTrips;

    public TripClient(RestClient.Builder restClientBuilder,
                      @Value("${services.trip-service.base-url}") String tripServiceBaseUrl,
                      @Value("${services.trip-service.mock-completed-trips:false}") boolean mockCompletedTrips) {
        this.restClient = restClientBuilder.requestInterceptor((request, body, execution) -> {
            String correlationId = MDC.get(CorrelationIdFilter.MDC_KEY);
            if (correlationId != null && !correlationId.isBlank()) {
                request.getHeaders().set(CorrelationIdFilter.HEADER, correlationId);
            }
            return execution.execute(request, body);
        }).build();
        this.tripServiceBaseUrl = tripServiceBaseUrl;
        this.mockCompletedTrips = mockCompletedTrips;
    }

    public TripLookupResponse fetchCompletedTrip(Long tripId) {
        if (mockCompletedTrips) {
            return new TripLookupResponse(tripId, TripStatus.COMPLETED, null, null);
        }

        try {
            TripLookupResponse trip = restClient.get()
                    .uri(tripServiceBaseUrl + "/v1/trips/{id}", tripId)
                    .retrieve()
                    .body(TripLookupResponse.class);

            if (trip == null) {
                throw new ResourceNotFoundException("Trip %d was not found".formatted(tripId));
            }
            if (trip.status() != TripStatus.COMPLETED) {
                throw new TripNotRateableException("Trip %d is %s; only COMPLETED trips can be rated"
                        .formatted(tripId, trip.status()));
            }
            return trip;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Trip %d was not found".formatted(tripId));
        } catch (HttpClientErrorException ex) {
            throw new TripNotRateableException("Trip %d could not be verified by Trip Service".formatted(tripId));
        } catch (RestClientException ex) {
            throw new TripNotRateableException("Trip Service is unavailable; rating cannot be accepted");
        }
    }
}
