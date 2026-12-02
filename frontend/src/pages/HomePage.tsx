import { useQuery } from "@tanstack/react-query";
import { api } from "../api/client";
import { useAuth } from "../auth/AuthContext";

export default function HomePage() {
    const { user } = useAuth();
    const { data, isLoading, error } = useQuery({
        queryKey: ["applications"],
        queryFn: () => api<{ id: number; company: string }[]>("/applications"),
    });

    return (
        <div>
            <h2 className="text-2xl font-semibold text-slate-900">Welcome, {user?.fullName} 👋</h2>
            {isLoading && <p className="mt-4 text-slate-500">Loading applications…</p>}
            {error && <p className="mt-4 text-red-600">{error.message}</p>}
            {data && (
                <p className="mt-4 text-slate-600">
                    You're tracking <b>{data.length}</b> applications: {data.map((a) => a.company).join(", ")}
                </p>
            )}
        </div>
    );
}