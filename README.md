# Fixyl's Dashboard

Fixyl's Dashboard is a simple dashboard for Linux servers that is meant to run inside a Docker container, although it doesn't have to.

## Building

```sh
docker buildx build -t fixyldev/fixyls-dashboard:latest .
```

## Run

```sh
docker run -d -v /:/host:ro -p 8080:8080 fixyldev/fixyls-dashboard
```

or

```sh
docker run -d -v /:/host:ro --net=host fixyldev/fixyls-dashboard
```

if you want the container to be able to read the hostname of your host machine.

**Important:** This app will not work with Docker Desktop.
