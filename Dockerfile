FROM maven:3.9-eclipse-temurin-24 AS build

WORKDIR /build
COPY . .

RUN mvn -q -pl server -am package dependency:copy-dependencies \
    -DskipTests \
    -DincludeScope=runtime \
    -DoutputDirectory=/build/server/target/dependency

FROM eclipse-temurin:24-jre

WORKDIR /data
VOLUME ["/data"]

COPY --from=build /build/common/target/classes /opt/ezychat/common/classes
COPY --from=build /build/server/target/classes /opt/ezychat/server/classes
COPY --from=build /build/server/target/dependency /opt/ezychat/dependency

EXPOSE 3333

CMD ["java", "-cp", "/opt/ezychat/server/classes:/opt/ezychat/common/classes:/opt/ezychat/dependency/*", "com.vtaveira.EzyChatServerApp"]
