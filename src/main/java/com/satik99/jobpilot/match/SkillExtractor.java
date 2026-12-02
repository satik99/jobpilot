package com.satik99.jobpilot.match;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class SkillExtractor {

    public record JobSkills(Set<String> required, Set<String> optional) {}

    private static final Pattern OPTIONAL_HINT = Pattern.compile(
            "(?i)nice to have|good to have|preferred|bonus|a plus|optional");

    private final Map<String, Pattern> patterns = new LinkedHashMap<>();

    public SkillExtractor() {
        SkillCatalog.SKILLS.forEach((name, aliases) -> patterns.put(name, toPattern(aliases)));
    }

    /** All catalog skills mentioned anywhere in the text. */
    public Set<String> find(String text) {
        Set<String> found = new LinkedHashSet<>();
        patterns.forEach((name, p) -> {
            if (p.matcher(text).find()) found.add(name);
        });
        return found;
    }

    /** Skills after a "Nice to have" / "Preferred" line count as optional. */
    public JobSkills fromJobDescription(String jd) {
        Set<String> required = new LinkedHashSet<>();
        Set<String> optional = new LinkedHashSet<>();
        boolean inOptionalSection = false;
        for (String line : jd.split("\\R")) {
            if (OPTIONAL_HINT.matcher(line).find()) inOptionalSection = true;
            (inOptionalSection ? optional : required).addAll(find(line));
        }
        optional.removeAll(required);   // if it's required anywhere, it's required
        return new JobSkills(required, optional);
    }

    private static Pattern toPattern(List<String> aliases) {
        String alternatives = aliases.stream().map(Pattern::quote).collect(Collectors.joining("|"));
        // Custom word boundaries so "Java" doesn't match inside "JavaScript"
        // and "C++" / ".NET" (which contain symbols) still work.
        return Pattern.compile("(?<![A-Za-z0-9])(?:" + alternatives + ")(?![A-Za-z0-9+#])",
                Pattern.CASE_INSENSITIVE);
    }
}