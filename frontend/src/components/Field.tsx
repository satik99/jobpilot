import type { InputHTMLAttributes } from "react";

type Props = { label: string; error?: string } & InputHTMLAttributes<HTMLInputElement>;

export default function Field({ label, error, ...input }: Props) {
    return (
        <label className="block">
            <span className="text-sm font-medium text-slate-700">{label}</span>
            <input
                {...input}
                className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-200"
            />
            {error && <span className="mt-1 block text-sm text-red-600">{error}</span>}
        </label>
    );
}