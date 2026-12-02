import {
    DndContext, DragOverlay, PointerSensor, useSensor, useSensors,
    type DragEndEvent, type DragStartEvent,
} from "@dnd-kit/core";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useMemo, useState } from "react";
import { applicationsApi } from "../api/applications";
import type { ApplicationStatus, JobApplication } from "../api/types";
import AddApplicationDialog from "../components/AddApplicationDialog";
import { CardView } from "../components/ApplicationCard";
import BoardColumn from "../components/BoardColumn";
import { STATUSES } from "../lib/status";

const KEY = ["applications"];

export default function BoardPage() {
    const queryClient = useQueryClient();
    const { data: apps = [], isLoading, error } = useQuery({ queryKey: KEY, queryFn: applicationsApi.list });
    const [search, setSearch] = useState("");
    const [activeId, setActiveId] = useState<number | null>(null);
    const [showAdd, setShowAdd] = useState(false);
    const [toast, setToast] = useState<string | null>(null);

    // Drag starts only after moving 5px, so a plain click still works as a click
    const sensors = useSensors(useSensor(PointerSensor, { activationConstraint: { distance: 5 } }));

    const move = useMutation({
        mutationFn: (vars: { id: number; status: ApplicationStatus }) =>
            applicationsApi.changeStatus(vars.id, vars.status),

        // Optimistic update: move the card in the cache BEFORE the server answers
        onMutate: async ({ id, status }) => {
            await queryClient.cancelQueries({ queryKey: KEY });
            const previous = queryClient.getQueryData<JobApplication[]>(KEY);
            queryClient.setQueryData<JobApplication[]>(KEY, (old) =>
                old?.map((a) => (a.id === id ? { ...a, status } : a)));
            return { previous };
        },
        // Server said no → put the card back where it was
        onError: (err, _vars, context) => {
            queryClient.setQueryData(KEY, context?.previous);
            setToast(`Couldn't move card: ${err.message}`);
        },
        // Either way, re-sync with the server
        onSettled: () => queryClient.invalidateQueries({ queryKey: KEY }),
    });

    const filtered = useMemo(() => {
        const q = search.trim().toLowerCase();
        return q
            ? apps.filter((a) => a.company.toLowerCase().includes(q) || a.roleTitle.toLowerCase().includes(q))
            : apps;
    }, [apps, search]);

    const activeApp = apps.find((a) => a.id === activeId) ?? null;

    function onDragStart(e: DragStartEvent) {
        setActiveId(Number(e.active.id));
    }

    function onDragEnd(e: DragEndEvent) {
        setActiveId(null);
        const app = apps.find((a) => a.id === Number(e.active.id));
        const target = e.over?.id as ApplicationStatus | undefined;
        if (app && target && app.status !== target) {
            move.mutate({ id: app.id, status: target });
        }
    }

    if (isLoading) return <p className="text-slate-500">Loading board…</p>;
    if (error) return <p className="text-red-600">{error.message}</p>;

    return (
        <div>
            <div className="mb-6 flex flex-wrap items-center gap-3">
                <h2 className="mr-auto text-2xl font-semibold text-slate-900">Applications</h2>
                <input placeholder="Search company or role…" value={search} onChange={(e) => setSearch(e.target.value)}
                       className="w-64 rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none" />
                <button onClick={() => setShowAdd(true)}
                        className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700">
                    + Add application
                </button>
            </div>

            {toast && (
                <div className="mb-4 flex items-center justify-between rounded-lg bg-rose-50 px-4 py-2 text-sm text-rose-700">
                    <span>{toast}</span>
                    <button onClick={() => setToast(null)}>✕</button>
                </div>
            )}

            <DndContext sensors={sensors} onDragStart={onDragStart} onDragEnd={onDragEnd}
                        onDragCancel={() => setActiveId(null)}>
                <div className="flex gap-4 overflow-x-auto pb-4">
                    {STATUSES.map((s) => (
                        <BoardColumn key={s.value} status={s.value} label={s.label} dot={s.dot}
                                     apps={filtered.filter((a) => a.status === s.value)} />
                    ))}
                </div>
                <DragOverlay>{activeApp ? <CardView app={activeApp} dragging /> : null}</DragOverlay>
            </DndContext>

            {showAdd && <AddApplicationDialog onClose={() => setShowAdd(false)} />}
        </div>
    );
}