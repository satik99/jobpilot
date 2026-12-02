package com.satik99.jobpilot.match;

import com.satik99.jobpilot.match.SkillExtractor.JobSkills;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class SkillMatcher {

    public record SkillMatch(List<String> matched, List<String> missingRequired,
                             List<String> missingOptional, double coverage) {}

    /** Required skills count 1 point, nice-to-haves 0.5. Coverage is 0..1. */
    public static SkillMatch compare(JobSkills job, Set<String> resumeSkills) {
        List<String> matched = new ArrayList<>();
        List<String> missingRequired = new ArrayList<>();
        List<String> missingOptional = new ArrayList<>();
        int requiredHits = 0, optionalHits = 0;

        for (String s : job.required()) {
            if (resumeSkills.contains(s)) { matched.add(s); requiredHits++; }
            else missingRequired.add(s);
        }
        for (String s : job.optional()) {
            if (resumeSkills.contains(s)) { matched.add(s); optionalHits++; }
            else missingOptional.add(s);
        }
        double possible = job.required().size() + 0.5 * job.optional().size();
        double coverage = possible == 0 ? 0 : (requiredHits + 0.5 * optionalHits) / possible;
        return new SkillMatch(matched, missingRequired, missingOptional, coverage);
    }

    private SkillMatcher() {}
}