
# Build stage
FROM maven:3.9-eclipse-temurin-25 AS builder

WORKDIR /build
COPY . .

RUN mvn -B -ntp -pl comitas-core -am package \
    && cp comitas-core/target/comitas-core-*.jar /tmp/server.jar

# Create a minimal Java 25 runtime
# glibc based (Ubuntu 24.04): libdave, the voice encryption, needs glibc 2.38+ and libstdc++, it doesn't run on musl (Alpine)
FROM eclipse-temurin:25-jdk-noble AS jre-builder

WORKDIR /srv
COPY --from=builder /tmp/server.jar /srv/server.jar

# Detect required Java modules and build a trimmed runtime
RUN set -eu; \
    MODULES="$(jdeps \
        --multi-release 25 \
        --ignore-missing-deps \
        --print-module-deps \
        /srv/server.jar)" \
    && echo "Detected modules: $MODULES" \
    && test -n "$MODULES" \
    && jlink \
        --add-modules "${MODULES},jdk.crypto.ec" \
        --strip-debug \
        --no-man-pages \
        --no-header-files \
        --compress=zip-9 \
        --output /opt/java-minimal

# Minimal runtime image, the same Ubuntu release the JDK above is built on
FROM ubuntu:24.04

WORKDIR /srv

RUN apt-get update \
    && apt-get upgrade -y \
    && apt-get install -y --no-install-recommends ca-certificates libstdc++6 \
    && rm -rf /var/lib/apt/lists/*

COPY --from=jre-builder /opt/java-minimal /opt/java
COPY --from=jre-builder /srv/server.jar /srv/server.jar

# Plugins run inside the server process, so it shouldn't run as root
RUN groupadd --system comitas \
    && useradd --system --gid comitas --home-dir /srv --no-create-home --shell /usr/sbin/nologin comitas \
    && mkdir -p /srv/data && touch /srv/server.properties \
    && chown -R comitas:comitas /srv

USER comitas

CMD ["/opt/java/bin/java", "--enable-native-access=ALL-UNNAMED", "-jar", "server.jar"]
