import { useState, type FormEvent } from "react";
import { Link, Navigate, useNavigate } from "react-router";
import { ApiError } from "../api/client";
import { useAuth } from "../auth/AuthContext";
import AuthCard from "../components/AuthCard";
import Field from "../components/Field";

export default function LoginPage() {
    const { user, login } = useAuth();
    const navigate = useNavigate();
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState<string | null>(null);
    const [submitting, setSubmitting] = useState(false);

    if (user) return <Navigate to="/" replace />;

    async function onSubmit(e: FormEvent) {
        e.preventDefault();
        setError(null);
        setSubmitting(true);
        try {
            await login(email, password);
            navigate("/");
        } catch (err) {
            setError(err instanceof ApiError ? err.message : "Something went wrong");
        } finally {
            setSubmitting(false);
        }
    }

    return (
        <AuthCard title="Sign in to track your job search">
            <form onSubmit={onSubmit} className="space-y-4">
                <Field label="Email" type="email" required value={email} onChange={(e) => setEmail(e.target.value)} />
                <Field label="Password" type="password" required value={password} onChange={(e) => setPassword(e.target.value)} />
                {error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700">{error}</p>}
                <button disabled={submitting}
                        className="w-full rounded-lg bg-indigo-600 py-2 font-medium text-white hover:bg-indigo-700 disabled:opacity-50">
                    {submitting ? "Signing in…" : "Sign in"}
                </button>
            </form>
            <p className="mt-6 text-center text-sm text-slate-500">
                New here? <Link to="/register" className="font-medium text-indigo-600">Create an account</Link>
            </p>
        </AuthCard>
    );
}