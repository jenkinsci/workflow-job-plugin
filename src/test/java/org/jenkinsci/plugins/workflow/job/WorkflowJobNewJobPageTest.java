package org.jenkinsci.plugins.workflow.job;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

import org.htmlunit.html.HtmlPage;
import org.jenkinsci.plugins.workflow.cps.CpsFlowDefinition;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

/**
 * The job page of a Pipeline, with the new job page of core on and off.
 */
@WithJenkins
class WorkflowJobNewJobPageTest {

    private static final String NEW_JOB_PAGE_DEFAULT = "new-job-page.flag.defaultValue";

    private JenkinsRule r;

    @BeforeEach
    void beforeEach(JenkinsRule rule) {
        r = rule;
    }

    @AfterEach
    void afterEach() {
        System.clearProperty(NEW_JOB_PAGE_DEFAULT);
    }

    @Test
    void newJobPageLeavesArtifactsToTheBuild() throws Exception {
        WorkflowJob p = jobWithArtifact();
        System.setProperty(NEW_JOB_PAGE_DEFAULT, "true");

        String page = jobPage(p);

        if (coreHasArtifactsTab()) {
            assertThat(page, not(containsString("Last Successful Artifacts")));
        } else {
            // the new build page of this core has no other way to reach the artifacts
            assertThat(page, containsString("Last Successful Artifacts"));
        }
    }

    @Test
    void classicJobPageListsArtifacts() throws Exception {
        WorkflowJob p = jobWithArtifact();

        assertThat(jobPage(p), containsString("Last Successful Artifacts"));
    }

    private WorkflowJob jobWithArtifact() throws Exception {
        WorkflowJob p = r.createProject(WorkflowJob.class, "p");
        p.setDefinition(new CpsFlowDefinition(
                "node { writeFile file: 'app.txt', text: 'built'; archiveArtifacts 'app.txt' }", true));
        r.buildAndAssertSuccess(p);
        return p;
    }

    private String jobPage(WorkflowJob p) throws Exception {
        try (JenkinsRule.WebClient wc = r.createWebClient().withJavaScriptEnabled(false)) {
            HtmlPage page = wc.getPage(p);
            return page.getWebResponse().getContentAsString();
        }
    }

    private static boolean coreHasArtifactsTab() {
        try {
            Class.forName("jenkins.run.ArtifactsTab");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
