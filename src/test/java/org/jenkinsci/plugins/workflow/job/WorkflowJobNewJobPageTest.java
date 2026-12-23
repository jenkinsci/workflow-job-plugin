package org.jenkinsci.plugins.workflow.job;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

import hudson.model.User;
import java.util.Map;
import jenkins.model.experimentalflags.UserExperimentalFlagsProperty;
import org.jenkinsci.plugins.workflow.cps.CpsFlowDefinition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

/**
 * The job page of a Pipeline, with the new job page of core on and off.
 */
@WithJenkins
class WorkflowJobNewJobPageTest {

    private JenkinsRule r;

    @BeforeEach
    void beforeEach(JenkinsRule rule) throws Exception {
        r = rule;
        r.jenkins.setSecurityRealm(r.createDummySecurityRealm());
        User.getById("classic", true)
                .addProperty(new UserExperimentalFlagsProperty(Map.of("new-job-page.flag", "false")));
        User.getById("newjob", true)
                .addProperty(new UserExperimentalFlagsProperty(Map.of("new-job-page.flag", "true")));
    }

    @Test
    void newJobPageLeavesArtifactsToTheBuild() throws Exception {
        WorkflowJob p = jobWithArtifact();

        assertThat(jobPage("newjob", p), not(containsString("Last Successful Artifacts")));
    }

    @Test
    void classicJobPageListsArtifacts() throws Exception {
        WorkflowJob p = jobWithArtifact();

        assertThat(jobPage("classic", p), containsString("Last Successful Artifacts"));
    }

    private WorkflowJob jobWithArtifact() throws Exception {
        WorkflowJob p = r.createProject(WorkflowJob.class, "p");
        p.setDefinition(new CpsFlowDefinition(
                "node { writeFile file: 'app.txt', text: 'built'; archiveArtifacts 'app.txt' }", true));
        r.buildAndAssertSuccess(p);
        return p;
    }

    private String jobPage(String user, WorkflowJob p) throws Exception {
        try (JenkinsRule.WebClient wc =
                r.createWebClient().withJavaScriptEnabled(false).login(user)) {
            return wc.getPage(p).getWebResponse().getContentAsString();
        }
    }
}
