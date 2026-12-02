import { useMutation, useQueryClient } from "@tanstack/react-query";
import { useState, type ChangeEvent, type FormEvent } from "react";
import { applicationsApi } from "../api/applications";
import { ApiError } from "../api/client";
import type { ApplicationStatus } from "../api/types";
import { STATUSES } from "../lib/status";
import Field from "./Field";

const inputClass =
    "mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-200";

export default function AddApplicationDialog({ onClose }: { onClose: () => void }) {
    const queryClient = useQueryClient();
    const [form, setForm] = useState({
        company: "", roleTitle: "", location: "", jobUrl: "",
        status: "WISHLIST" as ApplicationStatus, jobDescription: "",
    });

    const create = useMutation({
        mutationFn: () =>
            applicationsApi.create({
                ...form,
                location: form.location || null,
                jobUrl: form.jobUrl || null,
                jobDescription: form.jobDescription || null,
            }),
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ["applications"] });
            onClose();
        },
    });

    const fieldErrors = create.error instanceof ApiError ? create.error.fieldErrors : {};
    const set = (key: keyof typeof form) =>
        (e: ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>) =>
            setForm({ ...form, [key]: e.target.value });

    function onSubmit(e: FormEvent) {
        e.preventDefault();
        create.mutate();
    }

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/40 p-4" onClick={onClose}>
            <form onSubmit={onSubmit} onClick={(e) => e.stopPropagation()}
                  className="w-full max-w-lg space-y-4 rounded-2xl bg-white p-6 shadow-xl">
                <h2 className="text-lg font-semibold text-slate-900">Add application</h2>

                <div className="grid grid-cols-2 gap-3">
                    <Field label="Company" value={form.company} onChange={set("company")} error={fieldErrors.company} />
                    <Field label="Role" value={form.roleTitle} onChange={set("roleTitle")} error={fieldErrors.roleTitle} />
                    <Field label="Location" value={form.location} onChange={set("location")} error={fieldErrors.location} />
                    <label className="block">
                        <span className="text-sm font-medium text-slate-700">Status</span>
                        <select value={form.status} onChange={set("status")} className={inputClass}>
                            {STATUSES.map((s) => <option key={s.value} value={s.value}>{s.label}</option>)}
                        </select>
                    </label>
                </div>

                <Field label="Job posting URL" placeholder="https://…" value={form.jobUrl}
                       onChange={set("jobUrl")} error={fieldErrors.jobUrl} />

                <label className="block">
                    <span className="text-sm font-medium text-slate-700">Job description (paste it for AI matching)</span>
                    <textarea rows={5} value={form.jobDescription} onChange={set("jobDescription")} className={inputClass} />
                    {fieldErrors.jobDescription && <span className="text-sm text-red-600">{fieldErrors.jobDescription}</span>}
                </label>

                {create.error && !Object.keys(fieldErrors).length && (
                    <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700">{create.error.message}</p>
                )}

                <div className="flex justify-end gap-2">
                    <button type="button" onClick={onClose} className="rounded-lg px-4 py-2 text-slate-600 hover:bg-slate-100">
                        Cancel
                    </button>
                    <button disabled={create.isPending}
                            className="rounded-lg bg-indigo-600 px-4 py-2 font-medium text-white hover:bg-indigo-700 disabled:opacity-50">
                        {create.isPending ? "Saving…" : "Save"}
                    </button>
                </div>
            </form>
        </div>
    );
}