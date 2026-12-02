import { api } from "./client";
import type { BestMatch, MatchReport, ResumeDetail, ResumeSummary } from "./types";

export const resumesApi = {
    list: () => api<ResumeSummary[]>("/resumes"),
    get: (id: number) => api<ResumeDetail>(`/resumes/${id}`),
    upload: (file: File, title: string) => {
        const body = new FormData();
        body.append("file", file);
        if (title.trim()) body.append("title", title.trim());
        return api<ResumeDetail>("/resumes", { method: "POST", body });
    },
    remove: (id: number) => api<void>(`/resumes/${id}`, { method: "DELETE" }),
    bestMatches: (id: number) => api<BestMatch[]>(`/resumes/${id}/best-matches`),
};

export const matchesApi = {
    run: (applicationId: number, resumeId: number) =>
        api<MatchReport>(`/applications/${applicationId}/match`, {
            method: "POST",
            body: JSON.stringify({ resumeId }),
        }),
    history: (applicationId: number) => api<MatchReport[]>(`/applications/${applicationId}/matches`),
};