FROM jenkins/jenkins:lts-jdk21

USER root
RUN apt-get update && apt-get install -y --no-install-recommends \
    chromium curl docker.io git maven python3 ca-certificates \
    && rm -rf /var/lib/apt/lists/*

ARG COMPOSE_VERSION=v2.32.4
RUN mkdir -p /usr/local/lib/docker/cli-plugins \
    && curl -fsSL "https://github.com/docker/compose/releases/download/${COMPOSE_VERSION}/docker-compose-linux-x86_64" \
       -o /usr/local/lib/docker/cli-plugins/docker-compose \
    && chmod +x /usr/local/lib/docker/cli-plugins/docker-compose

RUN jenkins-plugin-cli --plugins workflow-aggregator git junit pipeline-stage-view timestamper
USER jenkins
