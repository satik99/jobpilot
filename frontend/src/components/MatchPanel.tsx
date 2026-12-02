import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useState } from "react";
import { Link } from "react-router";
import { matchesApi, resumesApi } from "../api/resumes";
import type { JobApplication } from "../api/types";
import ScoreRing from "./ScoreRing";
import SkillChips from "./SkillChips";

export default function MatchPanel({ app }: { app: JobApplication }) {
    const queryClient = useQueryClient();
    const resumes = useQuery({ queryKey: ["resumes"], queryFn: resumesApi.list });
    const history = useQuery({ queryKey: ["matches", app.id], queryFn: () => matchesApi.history(app.id) });
    const [resumeId, setResumeId] = useState<number | null>(null);

    const selected = resumeId ?? resumes.data?.[0]?.id ?? null;   // default: newest resume
    const run = useMutation({
        mutationFn: () => matchesApi.run(app.id, selected!),
        onSuccess: () => queryClient.invalidateQueries({ queryKey: ["matches", app.id] }),
    });

    const latest = history.data?.[0];
    const hasJd = !!app.jobDescription?.trim();

    return (
        <section className="rounded-2xl bg-white p-6 shadow-sm ring-1 ring-slate-200">
            <h3 className="text-lg font-semibold text-slate-900">AI resume match</h3>

            {!hasJd ? (
                <p className="mt-2 text-sm text-slate-500">Paste the job description in Details and save to enable matching.</p>
            ) : resumes.data?.length === 0 ? (
                <p className="mt-2 text-sm text-slate-500">
                    Upload a resume first on the <Link to="/resumes" className="text-indigo-600">Resumes</Link> page.
                </p>
            ) : (
                <div className="mt-4 flex gap-2">
                    <select value={selected ?? ""} onChange={(e) => setResumeId(Number(e.target.value))}
                            className="flex-1 rounded-lg border border-slate-300 px-3 py-2 text-sm">
                        {resumes.data?.map((r) => <option key={r.id} value={r.id}>{r.title}</option>)}
                    </select>
                    <button onClick={() => run.mutate()} disabled={!selected || run.isPending}
                            className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50">
                        {run.isPending ? "Analysing…" : "Run match"}
                    </button>
                </div>
            )}

            {run.error && <p className="mt-3 text-sm text-red-600">{run.error.message}</p>}

            {latest && (
                <div className="mt-6 space-y-5">
                    <div className="flex items-center gap-6">
                        <ScoreRing score={latest.overallScore} />
                        <dl className="space-y-1 text-sm text-slate-600">
                            <div>Skills: <b className="text-slate-900">{latest.skillScore}</b></div>
                            <div>Semantic: <b className="text-slate-900">{latest.semanticScore ?? "—"}</b></div>
                            <div className="text-xs text-slate-400">{new Date(latest.createdAt).toLocaleString()}</div>
                        </dl>
                    </div>

                    <p className="text-sm leading-relaxed text-slate-700">{latest.summary}</p>

                    <SkillChips title="Matched" skills={latest.matchedSkills} tone="good" />
                    <SkillChips title="Missing · required" skills={latest.missingRequired} tone="bad" />
                    <SkillChips title="Missing · nice to have" skills={latest.missingOptional} tone="warn" />

                    <div>
                        <p className="mb-1.5 text-xs font-medium uppercase tracking-wide text-slate-500">Suggestions</p>
                        <ul className="list-disc space-y-1.5 pl-5 text-sm text-slate-700">
                            {latest.suggestions.map((s, i) => <li key={i}>{s}</li>)}
                        </ul>
                    </div>

                    {history.data && history.data.length > 1 && (
                        <p className="text-xs text-slate-500">
                            Earlier scores (newest first): {history.data.slice(1, 6).map((h) => h.overallScore).join(" · ")}
                        </p>
                    )}
                </div>
            )}
        </section>
    );
}