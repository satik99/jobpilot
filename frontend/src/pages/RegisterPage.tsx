import { useState, type FormEvent } from "react";
import { Link, Navigate, useNavigate } from "react-router";
import { ApiError } from "../api/client";
import { useAuth } from "../auth/AuthContext";
import AuthCard from "../components/AuthCard";
import Field from "../components/Field";

export default function RegisterPage() {
    const { user, register } = useAuth();
    const navigate = useNavigate();
    const [form, setForm] = useState({ fullName: "", email: "", password: "" });
    const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
    const [error, setError] = useState<string | null>(null);
    const [submitting, setSubmitting] = useState(false);

    if (user) return <Navigate to="/" replace />;

    const update = (key: keyof typeof form) => (e: React.ChangeEvent<HTMLInputElement>) =>
        setForm({ ...form, [key]: e.target.value });

    async function onSubmit(e: FormEvent) {
        e.preventDefault();
        setError(null);
        setFieldErrors({});
        setSubmitting(true);
        try {
            await register(form.fullName, form.email, form.password);
            navigate("/");
        } catch (err) {
            if (err instanceof ApiError) {
                setFieldErrors(err.fieldErrors);   // per-field messages from Spring validation
                setError(err.message);
            } else {
                setError("Something went wrong");
            }
        } finally {
            setSubmitting(false);
        }
    }

    return (
        <AuthCard title="Create your account">
            <form onSubmit={onSubmit} className="space-y-4">
                <Field label="Full name" value={form.fullName} onChange={update("fullName")} error={fieldErrors.fullName} />
                <Field label="Email" type="email" value={form.email} onChange={update("email")} error={fieldErrors.email} />
                <Field label="Password (8+ characters)" type="password" value={form.password}
                       onChange={update("password")} error={fieldErrors.password} />
                {error && !Object.keys(fieldErrors).length && (
                    <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700">{error}</p>
                )}
                <button disabled={submitting}
                        className="w-full rounded-lg bg-indigo-600 py-2 font-medium text-white hover:bg-indigo-700 disabled:opacity-50">
                    {submitting ? "Creating account…" : "Create account"}
                </button>
            </form>
            <p className="mt-6 text-center text-sm text-slate-500">
                Already have an account? <Link to="/login" className="font-medium text-indigo-600">Sign in</Link>
            </p>
        </AuthCard>
    );
}