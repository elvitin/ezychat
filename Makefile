.PHONY: start client

IMAGE ?= ezychat-server
CONTAINER ?= ezychat-server
MAVEN_IMAGE ?= maven:3.9-eclipse-temurin-24
MAVEN_CACHE_VOLUME ?= ezychat-maven-cache
JAVA ?= java

export IMAGE CONTAINER
export MAVEN_IMAGE MAVEN_CACHE_VOLUME JAVA

client:
	@scripts/client.sh

start:
	@scripts/start.sh
