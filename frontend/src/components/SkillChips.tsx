const TONES = {
    good: "bg-emerald-50 text-emerald-700 ring-emerald-200",
    bad: "bg-rose-50 text-rose-700 ring-rose-200",
    warn: "bg-amber-50 text-amber-700 ring-amber-200",
};

export default function SkillChips({ title, skills, tone }: {
    title: string; skills: string[]; tone: keyof typeof TONES;
}) {
    if (skills.length === 0) return null;
    return (
        <div>
            <p className="mb-1.5 text-xs font-medium uppercase tracking-wide text-slate-500">{title}</p>
            <div className="flex flex-wrap gap-1.5">
                {skills.map((s) => (
                    <span key={s} className={`rounded-full px-2.5 py-0.5 text-xs font-medium ring-1 ${TONES[tone]}`}>{s}</span>
                ))}
            </div>
        </div>
    );
}