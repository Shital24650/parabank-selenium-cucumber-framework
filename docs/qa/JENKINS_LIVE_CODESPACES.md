# Jenkins live verification on a temporary GitHub Actions runner

This workflow starts a real Jenkins LTS controller inside an ephemeral GitHub-hosted runner, provisions a Pipeline job from this repository, and executes the repository Jenkinsfile. It does not require Codespaces, a paid cloud VM, a personal access token, or a long-running Jenkins server.

## How it works

1. The Jenkins Dockerfile builds a temporary Jenkins LTS image with Java 21, Maven, Docker CLI/Compose, Chromium, Python, curl, Git, and the Jenkins Pipeline/Git/JUnit plugins.
2. The Groovy init script configures an isolated, unauthenticated controller and creates a Pipeline job that checks out the pull-request branch. The controller is only published on the runner's loopback interface and is destroyed at the end of the workflow.
3. The GitHub Actions workflow starts the controller, triggers a real Jenkins build, waits for its result, exports the console log and archived reports, then removes the controller.
4. The Jenkins Pipeline runs the same stages: agent preflight, unit/lifecycle tests, local ParaBank startup, Karate API tests, Cucumber UI/API/E2E tests, metrics, JUnit publication, and report archiving.

The Jenkins controller is deliberately temporary and isolated. Do not reuse this unauthenticated setup on a public server or expose it to the internet.

## Trigger and inspect

The existing Tests workflow calls the reusable Jenkins workflow only for the dedicated ci/phase-14-jenkins-live-verification branch, so ordinary project branches do not incur this extra run. After this setup is merged, it can also be started manually from Actions → Jenkins live pipeline verification → Run workflow.

Open the workflow run and inspect the Run the real Jenkins Pipeline job. On success, the job summary records the Jenkins build number and result. Download the jenkins-live-evidence artifact for the Jenkins console log and archived Cucumber/metrics/Karate reports.

A successful run must show a genuine Jenkins build number and a SUCCESS result. If the run fails, use the controller log and Jenkins console log from the artifact to diagnose it. Do not describe a failed or incomplete run as successful.

## Runtime and network details

The Jenkins controller runs in a container on the GitHub-hosted runner. Its Pipeline agent uses the runner's Docker daemon through the mounted Docker socket. The local ParaBank container publishes port 8080 on the runner host; the Pipeline reaches it through host.docker.internal. Jenkins itself is mapped to runner loopback port 8090, not exposed publicly.

The workflow is an ephemeral verification lab, not evidence of production Jenkins administration, distributed agents, credentials management, controller backup/restore, or long-term availability. The GitHub Actions runner is destroyed after the job.

## Acceptance criteria

Do not mark Phase 14 complete until the workflow has completed a real Jenkins build successfully and its Jenkins build number, console output, JUnit result, and archived reports have been reviewed.
