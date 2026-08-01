.PHONY: start client

IMAGE ?= ezychat-server
CONTAINER ?= ezychat-server
MVN ?= ./mvnw

client:
	@$(MVN) -pl app -am install -DskipTests
	@$(MVN) -f app/pom.xml javafx:run

start:
	@docker build --tag $(IMAGE) .
	@docker rm --force $(CONTAINER) >/dev/null 2>&1 || true
	@cleanup() { docker rm --force $(CONTAINER) >/dev/null 2>&1 || true; }; \
	trap cleanup EXIT; \
	trap 'exit 130' INT; \
	trap 'exit 143' TERM; \
	docker run --detach --name $(CONTAINER) --publish 3333:3333 --volume ezychat-data:/data $(IMAGE); \
	make client
