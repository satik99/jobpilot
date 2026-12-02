export type User = { id: number; email: string; fullName: string };

export type AuthResponse = { accessToken: string; user: User };

export type ApplicationStatus =
    | "WISHLIST" | "APPLIED" | "ONLINE_ASSESSMENT" | "INTERVIEW" | "OFFER" | "REJECTED" | "WITHDRAWN";

export type JobApplication = {
    id: number;
    company: string;
    roleTitle: string;
    location: string | null;
    jobUrl: string | null;
    status: ApplicationStatus;
    salaryMin: number | null;
    salaryMax: number | null;
    jobDescription: string | null;
    notes: string | null;
    appliedOn: string | null;
    followUpOn: string | null;
    version: number;
    createdAt: string;
    updatedAt: string;
};

export type ApplicationInput = {
    company: string;
    roleTitle: string;
    location?: string | null;
    jobUrl?: string | null;
    status?: ApplicationStatus;
    salaryMin?: number | null;
    salaryMax?: number | null;
    jobDescription?: string | null;
    notes?: string | null;
    appliedOn?: string | null;
    followUpOn?: string | null;
};

export type StatusChange = {
    fromStatus: ApplicationStatus | null;
    toStatus: ApplicationStatus;
    changedAt: string;
};

export type ResumeSummary = { id: number; title: string; fileName: string; characters: number; createdAt: string };

export type ResumeDetail = { id: number; title: string; fileName: string; content: string; createdAt: string };

export type MatchReport = {
    id: number;
    applicationId: number;
    resumeId: number;
    overallScore: number;
    skillScore: number;
    semanticScore: number | null;
    matchedSkills: string[];
    missingRequired: string[];
    missingOptional: string[];
    summary: string;
    suggestions: string[];
    createdAt: string;
};

export type BestMatch = {
    applicationId: number;
    company: string;
    roleTitle: string;
    status: ApplicationStatus;
    similarity: number;
};