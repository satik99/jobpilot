import type { ApplicationStatus } from "../api/types";

export const STATUSES: { value: ApplicationStatus; label: string; dot: string }[] = [
    { value: "WISHLIST", label: "Wishlist", dot: "bg-slate-400" },
    { value: "APPLIED", label: "Applied", dot: "bg-blue-500" },
    { value: "ONLINE_ASSESSMENT", label: "Assessment", dot: "bg-amber-500" },
    { value: "INTERVIEW", label: "Interview", dot: "bg-violet-500" },
    { value: "OFFER", label: "Offer", dot: "bg-emerald-500" },
    { value: "REJECTED", label: "Rejected", dot: "bg-rose-500" },
    { value: "WITHDRAWN", label: "Withdrawn", dot: "bg-zinc-400" },
];

export const statusLabel = (s: ApplicationStatus) => STATUSES.find((x) => x.value === s)?.label ?? s;