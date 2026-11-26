include config.mk

format:
	./mvnw spotless:apply

start:
	./mvnw spring-boot:run

compile:
	./mvnw clean compile


build_backend:
	docker build -t $(BACKEND_NAME):$(BACKEND_VERSION) .
