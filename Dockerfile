# The recipe for the image that runs online. Two stages: the first has everything needed to build the app,
# and the second keeps only what is needed to run it.

# Maven is already in this image. ./mvnw would download it first and try only once, and a "too many requests" answer
# (429) to that download made a deploy fail. Keep the version equal to .mvn/wrapper/maven-wrapper.properties.
FROM maven:3.10.2-eclipse-temurin-25 AS build
WORKDIR /build
COPY . .
# No tests here: GitHub runs them on every push, and they need Docker themselves.
RUN mvn --batch-mode --no-transfer-progress -DskipTests package
# Unpacks the jar, because the start-up cache below does not work with a jar inside a jar.
RUN java -Djarmode=tools -jar target/evolution-*.jar extract --destination unpacked \
    && mv unpacked/evolution-*.jar unpacked/app.jar

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /build/unpacked/ ./
# Starts the app once and saves what Java learned, so that every later start is several times faster.
# The "training" profile lets it start without a database.
RUN java -XX:AOTCacheOutput=app.aot -Dspring.context.exit=onRefresh -Dspring.profiles.active=training -jar app.jar
# Fixed memory sizes. Left alone, Java starts so small on a 512 MB host that the cache does not fit, and then it
# refuses to start at all. The second line proves here, with the same sizes, that the cache can be used.
ENV APP_MEMORY="-XX:+UseSerialGC -Xms64m -Xmx192m"
RUN java -XX:AOTCache=app.aot $APP_MEMORY -cp app.jar -version
COPY start.sh ./
# From here on the app is not the administrator of its own container.
RUN useradd --system evolution
USER evolution
CMD ["sh", "start.sh"]
