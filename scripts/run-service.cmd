@echo off
set TRIP_SERVICE_MOCK_COMPLETED=true
cd /d "%~dp0.."
java -jar "build\libs\rating-feedback-service-0.0.1-SNAPSHOT.jar" > "rating-feedback-service.log" 2>&1
