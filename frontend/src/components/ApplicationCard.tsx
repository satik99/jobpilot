import { useDraggable } from "@dnd-kit/core";
import type { JobApplication } from "../api/types";
import { useNavigate } from "react-router";

function formatDate(iso: string) {
    return new Date(iso + "T00:00:00").toLocaleDateString(undefined, { day: "numeric", month: "short" });
}

/** Pure visual card: used on the board and in the drag overlay. */
export function CardView({ app, dragging = false }: { app: JobApplication; dragging?: boolean }) {
    const today = new Date().toLocaleDateString("en-CA"); // YYYY-MM-DD in local time
    const overdue = app.followUpOn !== null && app.followUpOn <= today;

    return (
        <div className={`rounded-xl bg-white p-3 shadow-sm ring-1 ring-slate-200 ${dragging ? "rotate-2 shadow-lg ring-indigo-300" : ""}`}>
            <p className="font-medium text-slate-900">{app.company}</p>
            <p className="text-sm text-slate-600">{app.roleTitle}</p>
            <div className="mt-2 flex flex-wrap gap-x-3 gap-y-1 text-xs text-slate-500">
                {app.location && <span>📍 {app.location}</span>}
                {app.appliedOn && <span>Applied {formatDate(app.appliedOn)}</span>}
                {app.followUpOn && (
                    <span className={overdue ? "font-medium text-rose-600" : ""}>Follow up {formatDate(app.followUpOn)}</span>
                )}
            </div>
        </div>
    );
}

/** The card as it sits on the board: draggable. */
export function DraggableCard({ app }: { app: JobApplication }) {
    const { attributes, listeners, setNodeRef, isDragging } = useDraggable({ id: app.id });
    const navigate = useNavigate();
    return (
        <div ref={setNodeRef} {...listeners} {...attributes}
             onClick={() => navigate(`/applications/${app.id}`)}
             className={`cursor-grab touch-none ${isDragging ? "opacity-30" : ""}`}>
            <CardView app={app} />
        </div>
    );
}