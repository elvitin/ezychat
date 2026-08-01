.PHONY: start client

IMAGE ?= ezychat-server
CONTAINER ?= ezychat-server
MAVEN_IMAGE ?= maven:3.9-eclipse-temurin-24
MAVEN_CACHE_VOLUME ?= ezychat-maven-cache
JAVA ?= java

client:
	@docker run --rm \
		--volume "$(CURDIR):/build" \
		--volume "$(MAVEN_CACHE_VOLUME):/root/.m2" \
		--workdir /build \
		$(MAVEN_IMAGE) \
		mvn -q -pl app -am install -DskipTests
	@docker run --rm \
		--volume "$(CURDIR):/build" \
		--volume "$(MAVEN_CACHE_VOLUME):/root/.m2" \
		--workdir /build \
		$(MAVEN_IMAGE) \
		mvn -q -f app/pom.xml dependency:copy-dependencies \
			-DincludeScope=runtime \
			-DoutputDirectory=/build/app/target/dependency
	@module_path="app/target/classes"; \
		for jar in app/target/dependency/*-linux.jar app/target/dependency/common-*.jar app/target/dependency/protobuf-java-*.jar app/target/dependency/slf4j-api-*.jar; do \
			module_path="$$module_path:$$jar"; \
		done; \
		$(JAVA) \
			--module-path "$$module_path" \
			--add-modules com.vtaveira.ui \
			--class-path "app/target/dependency/*" \
			--module com.vtaveira.ui/com.vtaveira.EzyChatApp

start:
	@docker build --tag $(IMAGE) .
	@docker rm --force $(CONTAINER) >/dev/null 2>&1 || true
	@cleanup() { docker rm --force $(CONTAINER) >/dev/null 2>&1 || true; }; \
	trap cleanup EXIT; \
	trap 'exit 130' INT; \
	trap 'exit 143' TERM; \
	docker run --detach --name $(CONTAINER) --publish 3333:3333 --volume ezychat-data:/data $(IMAGE); \
	make client
