# Jenkins live verification with GitHub Codespaces

This is a temporary, browser-based Jenkins lab for verifying the repository's existing `Jenkinsfile`. It is not a permanent Jenkins service or production deployment.

## 1. Create the Codespace

1. Open this repository on GitHub.
2. Select **Code** → **Codespaces** → **Create codespace on ci/phase-14-jenkins-live-verification**.
3. Keep the Codespace on its default 2-core size to conserve the included monthly allowance.
4. Wait for the dev container to finish building. The repository configuration installs Java 21, Maven, Docker-outside-of-Docker, Chromium, Python 3, and curl.
5. In the terminal, verify the tools:

```bash
java -version
mvn -version
docker compose version
chromium --version
python3 --version
curl --version
```

If `docker compose version` fails, stop here and resolve Docker access before starting Jenkins.

## 2. Start Jenkins LTS

The current Jenkins LTS requires Java 21 or newer. The Codespace is configured with Java 21.

```bash
mkdir -p "$HOME/.jenkins"
curl -fsSL https://get.jenkins.io/war-stable/latest/jenkins.war -o "$HOME/jenkins.war"
nohup java -DJENKINS_HOME="$HOME/.jenkins" -jar "$HOME/jenkins.war" --httpPort=8080 > "$HOME/jenkins.log" 2>&1 &
```

Wait for Jenkins to start:

```bash
for attempt in $(seq 1 60); do
  if curl -fsS http://127.0.0.1:8080/login >/dev/null; then
    echo "Jenkins is ready."
    break
  fi
  sleep 2
done
```

In the Codespace **Ports** panel, open port **8080**. Keep its visibility **Private**. If the port does not appear automatically, add port 8080 manually.

Retrieve the one-time unlock password in the terminal:

```bash
cat "$HOME/.jenkins/secrets/initialAdminPassword"
```

Paste it into the Jenkins unlock page. Choose **Install suggested plugins**, then create a temporary administrator account. Do not reuse an important password.

## 3. Create the Pipeline job

1. On the Jenkins dashboard, select **New Item**.
2. Enter `ParaBank-Regression-Pipeline`, select **Pipeline**, and choose **OK**.
3. Under **Pipeline**, set **Definition** to **Pipeline script from SCM**.
4. Set **SCM** to **Git**.
5. Set **Repository URL** to `https://github.com/Shital24650/parabank-selenium-cucumber-framework.git`.
6. Set **Branch Specifier** to `*/ci/phase-14-jenkins-live-verification`.
7. Set **Script Path** to `Jenkinsfile`.
8. Save the job, then select **Build Now**.

The repository is public, so no Git credentials are needed for checkout.

## 4. Verify and capture real evidence

A successful build must show all pipeline stages completed, including:

- Agent preflight
- Unit and lifecycle tests
- Start local ParaBank
- Karate API tests
- Cucumber UI/API/E2E tests
- Test metrics

Open the build and verify **Console Output**, **Test Result**, and **Artifacts**. Capture screenshots showing the Jenkins job name, build number, successful stage view, test results, and archived reports. Do not include the unlock password, administrator password, or other secrets in screenshots.

If a stage fails, preserve the relevant console output and diagnose the failure. Do not describe a failed or incomplete build as successful.

## 5. Stop the temporary environment

After evidence capture, stop the Jenkins process with:

```bash
pkill -f 'jenkins.war' || true
```

Then stop the Codespace from GitHub's Codespaces menu. This helps conserve monthly compute usage.

## Evidence and limitations

A Jenkins build number, successful stages, JUnit result, and archived artifacts are evidence of a real Jenkins controller execution. Codespaces is temporary: the controller is not a continuously hosted service, and this exercise does not demonstrate production Jenkins administration, distributed agents, credential integration, or long-term controller operations.

Do not mark this phase complete until an actual Jenkins build has run and its results have been reviewed.
