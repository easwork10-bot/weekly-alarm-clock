# Java 11 build environment, Java 8-compatible source/bytecode via Maven release.
FROM maven:3.9.9-eclipse-temurin-11@sha256:8d3b35643e52d707b16a3e9b52698be1b75c2b45beb5d0e37d35e881f0a18ced AS build
WORKDIR /workspace
COPY pom.xml ./
COPY WeeklyAlarmClock/WeeklyAlarmClock ./WeeklyAlarmClock/WeeklyAlarmClock
COPY src/test ./src/test
RUN mvn -B clean verify

FROM scratch AS artifacts
COPY --from=build /workspace/target/weekly-alarm-clock.jar /weekly-alarm-clock.jar
COPY --from=build /workspace/target/surefire-reports /test-reports

# Default container verifies domain tests offline; it does not launch Swing.
FROM build AS verification
CMD ["mvn", "-B", "-o", "test"]
