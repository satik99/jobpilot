import { useDroppable } from "@dnd-kit/core";
import type { ApplicationStatus, JobApplication } from "../api/types";
import { DraggableCard } from "./ApplicationCard";

type Props = { status: ApplicationStatus; label: string; dot: string; apps: JobApplication[] };

export default function BoardColumn({ status, label, dot, apps }: Props) {
    const { setNodeRef, isOver } = useDroppable({ id: status });

    return (
        <section ref={setNodeRef}
                 className={`flex w-72 shrink-0 flex-col rounded-2xl p-3 transition-colors ${isOver ? "bg-indigo-50 ring-2 ring-indigo-200" : "bg-slate-100"}`}>
            <header className="mb-3 flex items-center gap-2 px-1">
                <span className={`h-2.5 w-2.5 rounded-full ${dot}`} />
                <h3 className="text-sm font-semibold text-slate-700">{label}</h3>
                <span className="ml-auto rounded-full bg-white px-2 text-xs text-slate-500">{apps.length}</span>
            </header>
            <div className="flex min-h-24 flex-col gap-2">
                {apps.map((app) => <DraggableCard key={app.id} app={app} />)}
                {apps.length === 0 && (
                    <p className="rounded-xl border-2 border-dashed border-slate-200 p-4 text-center text-xs text-slate-400">
                        Drop here
                    </p>
                )}
            </div>
        </section>
    );
}