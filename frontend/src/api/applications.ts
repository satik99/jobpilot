import { api } from "./client";
import type { ApplicationInput, ApplicationStatus, JobApplication, StatusChange } from "./types";

export const applicationsApi = {
    list: () => api<JobApplication[]>("/applications"),
    get: (id: number) => api<JobApplication>(`/applications/${id}`),
    create: (input: ApplicationInput) =>
        api<JobApplication>("/applications", { method: "POST", body: JSON.stringify(input) }),
    update: (id: number, input: ApplicationInput) =>
        api<JobApplication>(`/applications/${id}`, { method: "PUT", body: JSON.stringify(input) }),
    changeStatus: (id: number, status: ApplicationStatus) =>
        api<JobApplication>(`/applications/${id}/status`, { method: "PATCH", body: JSON.stringify({ status }) }),
    remove: (id: number) => api<void>(`/applications/${id}`, { method: "DELETE" }),
    timeline: (id: number) => api<StatusChange[]>(`/applications/${id}/timeline`),
};