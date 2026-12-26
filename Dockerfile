# The recipe for the image that runs online. Two stages: the first has everything needed to build the app,
# and the second keeps only what is needed to run it.

FROM eclipse-temurin:25-jdk AS build
WORKDIR /build
COPY . .
# No tests here: GitHub runs them on every push, and they need Docker themselves.
RUN ./mvnw --batch-mode --no-transfer-progress -DskipTests package
# Unpacks the jar, because the start-up cache below does not work with a jar inside a jar.
RUN java -Djarmode=tools -jar target/evolution-*.jar extract --destination unpacked \
    && mv unpacked/evolution-*.jar unpacked/app.jar

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /build/unpacked/ ./
# Starts the app once and saves what Java learned, so that every later start is several times faster.
# The "training" profile lets it start without a database.
RUN java -XX:AOTCacheOutput=app.aot -Dspring.context.exit=onRefresh -Dspring.profiles.active=training -jar app.jar
# From here on the app is not the administrator of its own container.
RUN useradd --system evolution
USER evolution
# TieredStopAtLevel=1 trades some top speed for a quicker start, which suits a tenth of a processor.
CMD ["java", "-XX:AOTCache=app.aot", "-XX:TieredStopAtLevel=1", "-jar", "app.jar"]
