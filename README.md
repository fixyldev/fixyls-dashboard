# Fixyl's Dashboard

Fixyl's Dashboard is a simple dashboard for Linux servers that is meant to run inside a Docker container, although it doesn't have to.

**Important:** This app will not work with Docker Desktop.

## Installing

### Run

```sh
docker run -d \
  --name fixyls-dashboard \
  -p 8080:8080/tcp \
  -v /:/host:ro \
  --restart unless-stopped \
  ghcr.io/fixyldev/fixyls-dashboard:0.1.0-beta.2
```

### Compose

```yml
services:
  fixyls-dashboard:
    image: ghcr.io/fixyldev/fixyls-dashboard:0.1.0-beta.2
    container_name: fixyls-dashboard
    ports:
      - 8080:8080/tcp
    volumes:
      - /:/host:ro
    restart: unless-stopped
```

You can set the hostname displayed by the dashboard by specifying the `HOST_HOSTNAME` environment variable for the container.

## Building

### Docker

```sh
docker buildx build -t fixyldev/fixyls-dashboard:latest .
```

### Native

```sh
chmod +x ./gradlew && ./gradlew bootJar
```

The built JAR file will be located at `build/libs`.
