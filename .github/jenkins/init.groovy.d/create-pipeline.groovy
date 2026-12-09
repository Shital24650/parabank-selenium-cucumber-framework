import jenkins.model.Jenkins
import hudson.security.AuthorizationStrategy
import hudson.security.SecurityRealm
import hudson.plugins.git.GitSCM
import hudson.plugins.git.BranchSpec
import org.jenkinsci.plugins.workflow.job.WorkflowJob
import org.jenkinsci.plugins.workflow.cps.CpsScmFlowDefinition
import hudson.model.ParametersDefinitionProperty
import hudson.model.StringParameterDefinition

def instance = Jenkins.get()
instance.setSecurityRealm(SecurityRealm.NO_AUTHENTICATION)
instance.setAuthorizationStrategy(new AuthorizationStrategy.Unsecured())

def jobName = "ParaBank-Regression-Pipeline"
def job = instance.getItem(jobName)
if (job == null) {
    job = instance.createProject(WorkflowJob.class, jobName)
}

def branchName = System.getenv("JENKINS_PIPELINE_BRANCH") ?: "ci/phase-14-jenkins-live-verification"
def scm = new GitSCM("https://github.com/Shital24650/parabank-selenium-cucumber-framework.git")
scm.branches = [new BranchSpec("*/${branchName}")]
job.definition = new CpsScmFlowDefinition(scm, "Jenkinsfile")
job.addProperty(new ParametersDefinitionProperty(
    new StringParameterDefinition("TAGS", "not @known-issue", "Cucumber tag expression"),
    new StringParameterDefinition("BASE_URL", "http://host.docker.internal:8080/parabank", "ParaBank base URL reachable from this Jenkins agent")
))
job.save()
println("Created Jenkins Pipeline job '${jobName}' for branch '${branchName}'.")
