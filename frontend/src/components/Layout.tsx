import { useQueryClient } from "@tanstack/react-query";
import { useAuth } from "../auth/AuthContext";
import { Link, NavLink, Outlet, useNavigate } from "react-router";

export default function Layout() {
    const { user, logout } = useAuth();
    const queryClient = useQueryClient();
    const navigate = useNavigate();

    function handleLogout() {
        logout();
        queryClient.clear();   // don't leave this user's data cached for the next person
        navigate("/login");
    }

    return (
        <div className="min-h-screen bg-slate-50">
            <header className="border-b border-slate-200 bg-white">
                <div className="mx-auto flex max-w-7xl items-center justify-start px-6 py-3">
                    <Link to="/" className="text-lg font-semibold text-slate-900">✈️ JobPilot</Link>
                    <nav className="ml-8 mr-auto flex gap-1 text-sm">
                        {[["/", "Board"], ["/resumes", "Resumes"]].map(([to, label]) => (
                            <NavLink key={to} to={to} end
                                     className={({ isActive }) =>
                                         `rounded-lg px-3 py-1.5 ${isActive ? "bg-slate-100 font-medium text-slate-900" : "text-slate-600 hover:bg-slate-50"}`}>
                                {label}
                            </NavLink>
                        ))}
                    </nav>
                    <div className="flex items-center gap-4 text-sm">
                        <span className="text-slate-600">{user?.fullName}</span>
                        <button onClick={handleLogout} className="rounded-lg px-3 py-1.5 text-slate-600 hover:bg-slate-100">
                            Log out
                        </button>
                    </div>
                </div>
            </header>
            <main className="mx-auto max-w-7xl px-6 py-8">
                <Outlet />
            </main>
        </div>
    );
}