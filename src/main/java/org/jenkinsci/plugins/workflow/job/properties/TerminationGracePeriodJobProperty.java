package org.jenkinsci.plugins.workflow.job.properties;

import edu.umd.cs.findbugs.annotations.CheckForNull;
import edu.umd.cs.findbugs.annotations.NonNull;
import hudson.Extension;
import jenkins.model.OptionalJobProperty;
import org.jenkinsci.Symbol;
import org.jenkinsci.plugins.workflow.job.WorkflowJob;
import org.kohsuke.stapler.DataBoundConstructor;
import org.kohsuke.stapler.DataBoundSetter;

public final class TerminationGracePeriodJobProperty extends OptionalJobProperty<WorkflowJob> {
    private Integer termSeconds;
    private Integer killSeconds;

    @DataBoundConstructor
    public TerminationGracePeriodJobProperty() {}

    @CheckForNull
    public Integer getTermSeconds() {
        return termSeconds;
    }

    @DataBoundSetter
    public void setTermSeconds(@CheckForNull Integer termSeconds) {
        if (termSeconds != null && termSeconds < 0) {
            throw new IllegalArgumentException("termSeconds must be nonnegative");
        }
        this.termSeconds = termSeconds;
    }

    @CheckForNull
    public Integer getKillSeconds() {
        return killSeconds;
    }

    @DataBoundSetter
    public void setKillSeconds(@CheckForNull Integer killSeconds) {
        if (killSeconds != null && killSeconds < 0) {
            throw new IllegalArgumentException("killSeconds must be nonnegative");
        }
        this.killSeconds = killSeconds;
    }

    @Extension
    @Symbol("terminationGracePeriod")
    public static final class DescriptorImpl extends OptionalJobPropertyDescriptor {
        @NonNull
        @Override
        public String getDisplayName() {
            return Messages.termination_grace_period();
        }
    }
}
