# Stage 1: jar file building
FROM eclipse-temurin:21-jdk AS building

WORKDIR /root/workspace

COPY . .

RUN chmod +x mvnw

RUN --mount=type=cache,target=/root/.m2/repository \
    ./mvnw --batch-mode --no-transfer-progress -f pom.xml -N install -DskipTests && \
    ./mvnw --batch-mode --no-transfer-progress -f common-core/pom.xml clean install -DskipTests && \
    ./mvnw --batch-mode --no-transfer-progress -f transaction-ledger-service/pom.xml clean package -DskipTests

RUN cp transaction-ledger-service/target/*.jar ./application.jar




# Stage 2: jar file layers extraction
FROM eclipse-temurin:21-jre AS extraction

WORKDIR /root

COPY --from=building /root/workspace/application.jar ./application.jar

RUN java -Djarmode=tools -jar application.jar extract --layers --destination ./extracted

# Stage 3: runtime
FROM eclipse-temurin:21-jre AS runtime

WORKDIR /var/app

COPY --from=extraction /root/extracted/dependencies/            .
COPY --from=extraction /root/extracted/spring-boot-loader/      .
COPY --from=extraction /root/extracted/snapshot-dependencies/   .
COPY --from=extraction /root/extracted/application/             .

RUN groupadd --system app && useradd --system --gid app --no-create-home app
USER app

EXPOSE 8010

ENTRYPOINT ["sh", "-c", "exec java -jar ./application.jar"]