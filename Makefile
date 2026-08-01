.ONESHELL:
.SHELLFLAGS := -eu -c
.DEFAULT_GOAL := help

.PHONY: help start client

COMPOSE ?= docker compose
JAVA ?= java
SERVER_CONTAINER ?= ezychat-server
HOST_UID := $(shell id -u)
HOST_GID := $(shell id -g)
DOCKER_BUILDKIT ?= 0
COMPOSE_DOCKER_CLI_BUILD ?= 0

export HOST_UID HOST_GID DOCKER_BUILDKIT COMPOSE_DOCKER_CLI_BUILD

help:
	@printf '%s\n' \
		'EzyChat commands:' \
		'  make start   Build and start the Dockerized server.' \
		'  make client  Build and start one local JavaFX client.' \
		'' \
		'Run make client once for each additional frontend instance.'

start:
	docker rm --force $(SERVER_CONTAINER) >/dev/null 2>&1 || true
	$(COMPOSE) run --rm --build --service-ports server

client:
	$(COMPOSE) run --rm client-build
	module_path="app/target/classes"
	for jar in app/target/dependency/*-linux.jar app/target/dependency/common-*.jar app/target/dependency/protobuf-java-*.jar app/target/dependency/slf4j-api-*.jar; do
		module_path="$$module_path:$$jar"
	done
	$(JAVA) \
		--module-path "$$module_path" \
		--add-modules com.vtaveira.ui \
		--class-path "app/target/dependency/*" \
		--module com.vtaveira.ui/com.vtaveira.EzyChatApp
