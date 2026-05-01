# Rating & Feedback Service

Spring Boot microservice for collecting rider and driver feedback in the ride-hailing assignment.

## What it owns

- Trip ratings and feedback only.
- Its own database table, `ratings`.
- Rating summary reads, such as average driver/rider scores.
- Teacher-provided historical ratings from `src/main/resources/data/ride_trip_ratings.csv`.

It does not read another service database. Before accepting a rating, it calls Trip Service at `GET /v1/trips/{id}` and requires the trip status to be `COMPLETED`.

On startup, the service imports the provided CSV dataset idempotently. Each row is mapped as:

- `rating_id` -> `sourceRatingId`
- `trip_id` -> `tripId`
- `rider_id` -> `raterId` with `raterType=RIDER`
- `driver_id` -> `targetId` with `targetType=DRIVER`
- `rating` -> `score`
- `feedback`, `created_at` -> stored feedback and timestamp

Set `RATINGS_SEED_ENABLED=false` to disable startup import, or set `RATINGS_SEED_CSV_PATH=file:C:/path/to/ride_trip_ratings.csv` to load a different file.

## Endpoints

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/v1/trips/{tripId}/rating` | Submit a rating for a completed trip |
| GET | `/v1/trips/{tripId}/ratings` | List ratings for one trip |
| GET | `/v1/ratings` | List all imported and submitted ratings |
| GET | `/v1/ratings/{id}` | Read one rating |
| GET | `/v1/ratings/{targetType}/{targetId}/summary` | Rating count and average score for `RIDER` or `DRIVER` |
| GET | `/actuator/health` | Health check |
| GET | `/actuator/prometheus` | Prometheus/OpenMetrics metrics |

## Run locally

```powershell
gradle bootRun
```

The default local profile uses an in-memory H2 database and runs on port `8085`.

For standalone demos without the Trip Service running:

```powershell
$env:TRIP_SERVICE_MOCK_COMPLETED='true'
gradle bootRun
```

## Sample request

```powershell
curl -Method POST http://localhost:8085/v1/trips/101/rating `
  -Headers @{"Content-Type"="application/json"; "X-Correlation-Id"="demo-101"} `
  -Body '{
    "raterType": "RIDER",
    "raterId": 1,
    "targetType": "DRIVER",
    "targetId": 9,
    "score": 5,
    "feedback": "Clean car and smooth pickup."
  }'
```

Read the seeded average for driver `4`:

```powershell
curl http://localhost:8085/v1/ratings/DRIVER/4/summary
```

## Docker

```powershell
docker compose up --build
docker ps
```

The compose file starts PostgreSQL and the service. `TRIP_SERVICE_MOCK_COMPLETED` is enabled in compose so the rating workflow can be demonstrated independently.

## Kubernetes / Minikube

Build the image inside Minikube, then apply the manifests:

```powershell
minikube image build -t rating-feedback-service:latest .
kubectl apply -f k8s/secret.yaml
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/postgres.yaml
kubectl apply -f k8s/deployment.yaml
kubectl get pods
kubectl get svc
```

Access through NodePort `30085`:

```powershell
minikube service rating-feedback-service --url
```

## Observability

- Structured JSON logs include `correlationId` from `X-Correlation-Id`.
- Metrics exposed at `/actuator/prometheus`.
- Custom metrics:
  - `ratings_submitted_total`
  - `avg_driver_rating`
