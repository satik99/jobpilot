import { useMutation } from "@tanstack/react-query";
import { useState, type ChangeEvent } from "react";
import { applicationsApi } from "../api/applications";
import { ApiError } from "../api/client";
import type { JobApplication } from "../api/types";
import Field from "./Field";

const inputClass =
    "mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-200";

type FormState = {
    company: string; roleTitle: string; location: string; jobUrl: string;
    salaryMin: string; salaryMax: string; appliedOn: string; followUpOn: string;
    jobDescription: string; notes: string;
};

function toForm(a: JobApplication): FormState {
    return {
        company: a.company, roleTitle: a.roleTitle,
        location: a.location ?? "", jobUrl: a.jobUrl ?? "",
        salaryMin: a.salaryMin?.toString() ?? "", salaryMax: a.salaryMax?.toString() ?? "",
        appliedOn: a.appliedOn ?? "", followUpOn: a.followUpOn ?? "",
        jobDescription: a.jobDescription ?? "", notes: a.notes ?? "",
    };
}

const orNull = (s: string) => (s.trim() === "" ? null : s.trim());
const numOrNull = (s: string) => (s.trim() === "" ? null : Number(s));

export default function EditApplicationForm({ app, onSaved }: { app: JobApplication; onSaved: () => void }) {
    const [form, setForm] = useState(() => toForm(app));

    const save = useMutation({
        mutationFn: () =>
            applicationsApi.update(app.id, {
                company: form.company,
                roleTitle: form.roleTitle,
                location: orNull(form.location),
                jobUrl: orNull(form.jobUrl),
                salaryMin: numOrNull(form.salaryMin),
                salaryMax: numOrNull(form.salaryMax),
                appliedOn: orNull(form.appliedOn),
                followUpOn: orNull(form.followUpOn),
                jobDescription: orNull(form.jobDescription),
                notes: orNull(form.notes),
            }),
        onSuccess: onSaved,
    });

    const fe = save.error instanceof ApiError ? save.error.fieldErrors : {};
    const set = (key: keyof FormState) => (e: ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) =>
        setForm({ ...form, [key]: e.target.value });
    const dirty = JSON.stringify(form) !== JSON.stringify(toForm(app));

    return (
        <form onSubmit={(e) => { e.preventDefault(); save.mutate(); }}
              className="space-y-4 rounded-2xl bg-white p-6 shadow-sm ring-1 ring-slate-200">
            <h3 className="text-lg font-semibold text-slate-900">Details</h3>

            <div className="grid gap-3 sm:grid-cols-2">
                <Field label="Company" value={form.company} onChange={set("company")} error={fe.company} />
                <Field label="Role" value={form.roleTitle} onChange={set("roleTitle")} error={fe.roleTitle} />
                <Field label="Location" value={form.location} onChange={set("location")} error={fe.location} />
                <Field label="Job posting URL" value={form.jobUrl} onChange={set("jobUrl")} error={fe.jobUrl} />
                <Field label="Salary min" type="number" value={form.salaryMin} onChange={set("salaryMin")} error={fe.salaryMin} />
                <Field label="Salary max" type="number" value={form.salaryMax} onChange={set("salaryMax")} error={fe.salaryMax} />
                <Field label="Applied on" type="date" value={form.appliedOn} onChange={set("appliedOn")} />
                <Field label="Follow up on" type="date" value={form.followUpOn} onChange={set("followUpOn")} />
            </div>
            {fe.salaryRangeValid && <p className="text-sm text-red-600">{fe.salaryRangeValid}</p>}

            <label className="block">
                <span className="text-sm font-medium text-slate-700">Job description</span>
                <textarea rows={10} value={form.jobDescription} onChange={set("jobDescription")} className={inputClass} />
            </label>
            <label className="block">
                <span className="text-sm font-medium text-slate-700">Notes</span>
                <textarea rows={4} value={form.notes} onChange={set("notes")} className={inputClass} />
            </label>

            {save.error && !Object.keys(fe).length && <p className="text-sm text-red-600">{save.error.message}</p>}

            <div className="flex justify-end">
                <button disabled={!dirty || save.isPending}
                        className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-40">
                    {save.isPending ? "Saving…" : "Save changes"}
                </button>
            </div>
        </form>
    );
}