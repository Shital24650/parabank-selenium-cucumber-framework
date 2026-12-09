FROM jenkins/jenkins:lts-jdk21

USER root
RUN apt-get update && apt-get install -y --no-install-recommends \
    chromium curl git maven python3 ca-certificates tar \
    && rm -rf /var/lib/apt/lists/*

# Install the Docker CLI binary explicitly; the Pipeline talks to the runner's
# Docker daemon through the mounted socket, so it does not need a daemon here.
ARG DOCKER_CLI_VERSION=27.5.1
RUN curl -fsSL "https://download.docker.com/linux/static/stable/x86_64/docker-${DOCKER_CLI_VERSION}.tgz" \
    -o /tmp/docker-cli.tgz \
    && tar -xzf /tmp/docker-cli.tgz -C /tmp \
    && install -m 0755 /tmp/docker/docker /usr/local/bin/docker \
    && rm -rf /tmp/docker /tmp/docker-cli.tgz

ARG COMPOSE_VERSION=v2.32.4
RUN mkdir -p /usr/local/lib/docker/cli-plugins \
    && curl -fsSL "https://github.com/docker/compose/releases/download/${COMPOSE_VERSION}/docker-compose-linux-x86_64" \
       -o /usr/local/lib/docker/cli-plugins/docker-compose \
    && chmod +x /usr/local/lib/docker/cli-plugins/docker-compose

RUN jenkins-plugin-cli --plugins workflow-aggregator git junit pipeline-stage-view timestamper
USER jenkins
