import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Link, useNavigate, useParams } from "react-router";
import { applicationsApi } from "../api/applications";
import type { ApplicationStatus } from "../api/types";
import EditApplicationForm from "../components/EditApplicationForm";
import MatchPanel from "../components/MatchPanel";
import { STATUSES, statusLabel } from "../lib/status";

export default function ApplicationDetailPage() {
    const appId = Number(useParams().id);
    const navigate = useNavigate();
    const queryClient = useQueryClient();

    const app = useQuery({ queryKey: ["application", appId], queryFn: () => applicationsApi.get(appId) });
    const timeline = useQuery({ queryKey: ["timeline", appId], queryFn: () => applicationsApi.timeline(appId) });

    function refresh() {
        queryClient.invalidateQueries({ queryKey: ["application", appId] });
        queryClient.invalidateQueries({ queryKey: ["timeline", appId] });
        queryClient.invalidateQueries({ queryKey: ["applications"] });
    }

    const changeStatus = useMutation({
        mutationFn: (status: ApplicationStatus) => applicationsApi.changeStatus(appId, status),
        onSuccess: refresh,
    });

    const remove = useMutation({
        mutationFn: () => applicationsApi.remove(appId),
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ["applications"] });
            navigate("/");
        },
    });

    if (app.isLoading) return <p className="text-slate-500">Loading…</p>;
    if (app.error || !app.data) {
        return (
            <div>
                <p className="text-slate-600">Application not found.</p>
                <Link to="/" className="text-indigo-600">← Back to board</Link>
            </div>
        );
    }
    const a = app.data;

    return (
        <div className="space-y-6">
            <Link to="/" className="text-sm text-slate-500 hover:text-slate-700">← Back to board</Link>

            <div className="flex flex-wrap items-start justify-between gap-4">
                <div>
                    <h2 className="text-2xl font-semibold text-slate-900">{a.company}</h2>
                    <p className="text-slate-600">{a.roleTitle}</p>
                    {a.jobUrl && (
                        <a href={a.jobUrl} target="_blank" rel="noopener noreferrer"
                           className="mt-1 inline-block text-sm text-indigo-600 hover:underline">
                            View job posting ↗
                        </a>
                    )}
                </div>
                <div className="flex gap-2">
                    <select value={a.status} onChange={(e) => changeStatus.mutate(e.target.value as ApplicationStatus)}
                            className="rounded-lg border border-slate-300 px-3 py-2 text-sm">
                        {STATUSES.map((s) => <option key={s.value} value={s.value}>{s.label}</option>)}
                    </select>
                    <button onClick={() => { if (confirm(`Delete ${a.company}? This can't be undone.`)) remove.mutate(); }}
                            className="rounded-lg px-3 py-2 text-sm text-rose-600 hover:bg-rose-50">
                        Delete
                    </button>
                </div>
            </div>

            <div className="grid gap-6 lg:grid-cols-5">
                <div className="lg:col-span-3">
                    {/* key={version}: when the server changes the record (save, status change), reset the form to fresh data */}
                    <EditApplicationForm key={a.version} app={a} onSaved={refresh} />
                </div>

                <div className="space-y-6 lg:col-span-2">
                    <MatchPanel app={a} />

                    <section className="rounded-2xl bg-white p-6 shadow-sm ring-1 ring-slate-200">
                        <h3 className="text-lg font-semibold text-slate-900">Timeline</h3>
                        <ol className="mt-4 space-y-3 border-l-2 border-slate-200 pl-4">
                            {timeline.data?.map((t, i) => (
                                <li key={i} className="text-sm">
                                    <p className="text-slate-800">
                                        {t.fromStatus ? `${statusLabel(t.fromStatus)} → ` : "Created as "}
                                        <b>{statusLabel(t.toStatus)}</b>
                                    </p>
                                    <p className="text-xs text-slate-400">{new Date(t.changedAt).toLocaleString()}</p>
                                </li>
                            ))}
                        </ol>
                    </section>
                </div>
            </div>
        </div>
    );
}