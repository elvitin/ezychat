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
- GNU Make

## Starting the Application

Start the Dockerized server and the local JavaFX client with:

```bash
make start
```

The server listens on port `3333` inside Docker and is published on
`localhost:3333`. The JavaFX client runs locally so it can use the host's
graphical display.

Client compilation and dependency resolution run in the Java 24 Maven Docker
image using the named `ezychat-maven-cache` volume. The client does not use the
host Maven installation or host `~/.m2`; only the JavaFX runtime uses the host
JDK and display.

The client uses `EZY_CHAT_SERVER_HOST` and `EZY_CHAT_SERVER_PORT` for the server
endpoint. The defaults are `localhost` and `3333`:

```bash
EZY_CHAT_SERVER_HOST=localhost EZY_CHAT_SERVER_PORT=3333 make start
```

To run another frontend, leave `make start` running and use a second terminal:

```bash
make client
```

Each `make client` command starts one local JavaFX process. It does not build,
replace, or stop the Docker server, so any number of frontends can share the
same server. Use a different account in each active frontend; the server maps
connections by username, so multiple sessions for one username are not
supported.

Press `Ctrl-C` in the original `make start` terminal to close its client and
remove the session's server container. Closing an additional `make client`
process leaves the Docker server running. Server data is stored in Docker's
named `ezychat-data` volume and survives container restarts.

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
already running, or use `make start` to run the server and the first client
together.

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
