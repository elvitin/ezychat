# EzyChat

A chat application project with separate server and client (app) modules.

## Project Structure

The project is organized into two main modules:

- `server` - Backend server application
- `app` - Client application

## Technical Stack

- Java 24
- Maven
- JUnit 5 for testing
- Docker
- GNU Make

## Requirements

- Java Development Kit (JDK) 24
- Docker
- Docker Compose v2 (`docker compose`)
- GNU Make

## Starting the Application

Start the Dockerized server with:

```bash
make start
```

The server listens on port `3333` inside Docker and is published on
`localhost:3333`. It does not start a JavaFX client.

The server is defined in `compose.yaml`, uses the existing `Dockerfile`, and
stores its database and profile pictures in the named `ezychat-data` volume.

Client compilation and dependency resolution run in the `client-build` Compose
service using the Java 24 Maven image from GHCR and the named
`ezychat-maven-cache` volume. The server build uses the same GHCR image, so
startup does not depend on Docker Hub availability. The client does not use
the host Maven installation or host `~/.m2`; only the JavaFX runtime uses the
host JDK and display.

The client uses `EZY_CHAT_SERVER_HOST` and `EZY_CHAT_SERVER_PORT` for the server
endpoint. The defaults are `localhost` and `3333`:

```bash
EZY_CHAT_SERVER_HOST=localhost EZY_CHAT_SERVER_PORT=3333 make client
```

To run a frontend, leave `make start` running and use another terminal:

```bash
make client
```

Each `make client` command starts one local JavaFX process. It does not start,
replace, or stop the Docker server, so any number of frontends can share the
server. Use a different account in each active frontend; the server
maps connections by username, so multiple sessions for one username are not
supported.

`make start` stays in the foreground. Press `Ctrl-C` in that terminal to stop
and remove the Compose containers. The named volumes `ezychat-data` and
`ezychat-maven-cache` are preserved, so database, profile pictures, and Maven
data survive restarts. Closing an additional `make client` process leaves the
server running.

By default, profile pictures are stored as files under `/data/files` in the
`ezychat-data` volume, so `make start` has no external image pull dependency.
Set `EZY_CHAT_S3_ENDPOINT` when an S3-compatible service is available; this
switches profile-picture storage to that service.

## Building the Project

To build the project, run:

```bash
./mvnw clean install
```

## Running Tests

To execute the tests, run:

```bash
./mvnw test
```

## Project Modules

### Server Module

Contains the backend logic including:

- User management
- Authentication
- User validation rules:
    - Password must be at least 6 characters long

### App Module

Client-side JavaFX application. Run it with `make client` when the server is
already running. Use `make start` separately to run the server.

## Development

### User Registration

The system implements user registration with the following validations:

- Username
- Full Name
- Email
- Password (minimum 6 characters)

## Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is private and proprietary software.

## Project Status

🚧 Under Development

## Contact

- Project Owner: [Victor Rodrigues](https://github.com/elvitin)
