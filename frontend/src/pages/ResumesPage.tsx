import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useRef, useState, type ChangeEvent, type FormEvent } from "react";
import { Link } from "react-router";
import { resumesApi } from "../api/resumes";
import { statusLabel } from "../lib/status";

const MAX_BYTES = 2 * 1024 * 1024;

export default function ResumesPage() {
    const queryClient = useQueryClient();
    const resumes = useQuery({ queryKey: ["resumes"], queryFn: resumesApi.list });
    const [file, setFile] = useState<File | null>(null);
    const [title, setTitle] = useState("");
    const [fileError, setFileError] = useState<string | null>(null);
    const [rankFor, setRankFor] = useState<number | null>(null);
    const fileInput = useRef<HTMLInputElement>(null);

    const upload = useMutation({
        mutationFn: () => resumesApi.upload(file!, title),
        onSuccess: () => {
            setFile(null);
            setTitle("");
            if (fileInput.current) fileInput.current.value = "";
            queryClient.invalidateQueries({ queryKey: ["resumes"] });
        },
    });

    const remove = useMutation({
        mutationFn: (id: number) => resumesApi.remove(id),
        onSuccess: (_data, id) => {
            if (rankFor === id) setRankFor(null);
            queryClient.invalidateQueries({ queryKey: ["resumes"] });
        },
    });

    const ranking = useQuery({
        queryKey: ["best-matches", rankFor],
        queryFn: () => resumesApi.bestMatches(rankFor!),
        enabled: rankFor !== null,
    });

    function onFileChange(e: ChangeEvent<HTMLInputElement>) {
        const f = e.target.files?.[0] ?? null;
        // Quick feedback only; the server enforces the real limits
        setFileError(f && f.size > MAX_BYTES ? "File must be 2 MB or smaller." : null);
        setFile(f);
    }

    function onSubmit(e: FormEvent) {
        e.preventDefault();
        if (file && !fileError) upload.mutate();
    }

    return (
        <div className="space-y-6">
            <h2 className="text-2xl font-semibold text-slate-900">Resumes</h2>

            <form onSubmit={onSubmit} className="flex flex-wrap items-end gap-3 rounded-2xl bg-white p-6 shadow-sm ring-1 ring-slate-200">
                <label className="block">
                    <span className="text-sm font-medium text-slate-700">PDF resume</span>
                    <input ref={fileInput} type="file" accept="application/pdf,.pdf" onChange={onFileChange}
                           className="mt-1 block text-sm file:mr-3 file:rounded-lg file:border-0 file:bg-slate-100 file:px-3 file:py-2" />
                </label>
                <label className="block">
                    <span className="text-sm font-medium text-slate-700">Title (optional)</span>
                    <input value={title} onChange={(e) => setTitle(e.target.value)} placeholder="e.g. Backend resume"
                           className="mt-1 rounded-lg border border-slate-300 px-3 py-2 text-sm" />
                </label>
                <button disabled={!file || !!fileError || upload.isPending}
                        className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-40">
                    {upload.isPending ? "Uploading…" : "Upload"}
                </button>
                {(fileError || upload.error) && (
                    <p className="w-full text-sm text-red-600">{fileError ?? upload.error?.message}</p>
                )}
            </form>

            <div className="grid gap-6 lg:grid-cols-2">
                <ul className="space-y-3">
                    {resumes.data?.length === 0 && <p className="text-slate-500">No resumes yet.</p>}
                    {resumes.data?.map((r) => (
                        <li key={r.id} className={`flex items-center gap-3 rounded-xl bg-white p-4 shadow-sm ring-1 ${rankFor === r.id ? "ring-indigo-300" : "ring-slate-200"}`}>
                            <div className="mr-auto">
                                <p className="font-medium text-slate-900">{r.title}</p>
                                <p className="text-xs text-slate-500">
                                    {r.fileName} · {r.characters.toLocaleString()} characters · {new Date(r.createdAt).toLocaleDateString()}
                                </p>
                            </div>
                            <button onClick={() => setRankFor(r.id)} className="rounded-lg px-3 py-1.5 text-sm text-indigo-600 hover:bg-indigo-50">
                                Rank my jobs
                            </button>
                            <button onClick={() => { if (confirm(`Delete "${r.title}"?`)) remove.mutate(r.id); }}
                                    className="rounded-lg px-3 py-1.5 text-sm text-rose-600 hover:bg-rose-50">
                                Delete
                            </button>
                        </li>
                    ))}
                </ul>

                {rankFor !== null && (
                    <section className="rounded-2xl bg-white p-6 shadow-sm ring-1 ring-slate-200">
                        <h3 className="text-lg font-semibold text-slate-900">Best-fit jobs for this resume</h3>
                        {ranking.isLoading && <p className="mt-3 text-sm text-slate-500">Computing embeddings…</p>}
                        {ranking.error && <p className="mt-3 text-sm text-red-600">{ranking.error.message}</p>}
                        {ranking.data?.length === 0 && (
                            <p className="mt-3 text-sm text-slate-500">Add job descriptions to your applications to rank them.</p>
                        )}
                        <ol className="mt-4 space-y-3">
                            {ranking.data?.map((m, i) => (
                                <li key={m.applicationId}>
                                    <Link to={`/applications/${m.applicationId}`} className="block rounded-lg p-2 hover:bg-slate-50">
                                        <div className="flex justify-between text-sm">
                                            <span><b>{i + 1}. {m.company}</b> · {m.roleTitle}</span>
                                            <span className="text-slate-500">{statusLabel(m.status)}</span>
                                        </div>
                                        <div className="mt-1.5 h-2 rounded-full bg-slate-100">
                                            <div className="h-2 rounded-full bg-indigo-500" style={{ width: `${m.similarity}%` }} />
                                        </div>
                                        <p className="mt-0.5 text-xs text-slate-400">{m.similarity}% semantic similarity</p>
                                    </Link>
                                </li>
                            ))}
                        </ol>
                    </section>
                )}
            </div>
        </div>
    );
}