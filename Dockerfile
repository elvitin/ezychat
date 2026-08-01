FROM ghcr.io/carlossg/maven:3.9-eclipse-temurin-24 AS build

WORKDIR /build

COPY pom.xml ./
COPY app/pom.xml app/pom.xml
COPY common/pom.xml common/pom.xml
COPY server/pom.xml server/pom.xml

RUN mvn -q -pl server -am dependency:go-offline

COPY common common
COPY server server

RUN mvn -q -pl server -am package dependency:copy-dependencies \
    -DskipTests \
    -DincludeScope=runtime \
    -DoutputDirectory=/build/server/target/dependency

FROM ghcr.io/carlossg/maven:3.9-eclipse-temurin-24

WORKDIR /data
VOLUME ["/data"]

COPY --from=build /build/common/target/classes /opt/ezychat/common/classes
COPY --from=build /build/server/target/classes /opt/ezychat/server/classes
COPY --from=build /build/server/target/dependency /opt/ezychat/dependency

EXPOSE 3333

CMD ["java", "-cp", "/opt/ezychat/server/classes:/opt/ezychat/common/classes:/opt/ezychat/dependency/*", "com.vtaveira.EzyChatServerApp"]
