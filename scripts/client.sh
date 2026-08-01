#!/usr/bin/env bash
set -euo pipefail

repo_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$repo_dir"

: "${MAVEN_IMAGE:=maven:3.9-eclipse-temurin-24}"
: "${MAVEN_CACHE_VOLUME:=ezychat-maven-cache}"
: "${JAVA:=java}"

host_uid="$(id -u)"
host_gid="$(id -g)"

docker run --rm \
  --volume "$repo_dir:/build" \
  --entrypoint sh \
  "$MAVEN_IMAGE" \
  -c "for path in /build/app/target /build/common/target /build/server/target; do if [ -e \"\$path\" ]; then chown -R $host_uid:$host_gid \"\$path\"; fi; done"

docker run --rm \
  --volume "$MAVEN_CACHE_VOLUME:/cache" \
  --entrypoint sh \
  "$MAVEN_IMAGE" \
  -c "chown -R $host_uid:$host_gid /cache"

docker run --rm \
  --user "$host_uid:$host_gid" \
  --env HOME=/tmp \
  --env MAVEN_CONFIG=/cache \
  --volume "$repo_dir:/build" \
  --volume "$MAVEN_CACHE_VOLUME:/cache" \
  --workdir /build \
  --entrypoint mvn \
  "$MAVEN_IMAGE" \
  -q -Dmaven.repo.local=/cache/repository -pl app -am install -DskipTests

docker run --rm \
  --user "$host_uid:$host_gid" \
  --env HOME=/tmp \
  --env MAVEN_CONFIG=/cache \
  --volume "$repo_dir:/build" \
  --volume "$MAVEN_CACHE_VOLUME:/cache" \
  --workdir /build \
  --entrypoint mvn \
  "$MAVEN_IMAGE" \
  -q -Dmaven.repo.local=/cache/repository -f app/pom.xml dependency:copy-dependencies \
    -DincludeScope=runtime \
    -DoutputDirectory=/build/app/target/dependency

module_path="$repo_dir/app/target/classes"
for jar in \
  "$repo_dir"/app/target/dependency/*-linux.jar \
  "$repo_dir"/app/target/dependency/common-*.jar \
  "$repo_dir"/app/target/dependency/protobuf-java-*.jar \
  "$repo_dir"/app/target/dependency/slf4j-api-*.jar; do
  module_path="$module_path:$jar"
done

"$JAVA" \
  --module-path "$module_path" \
  --add-modules com.vtaveira.ui \
  --class-path "$repo_dir/app/target/dependency/*" \
  --module com.vtaveira.ui/com.vtaveira.EzyChatApp
