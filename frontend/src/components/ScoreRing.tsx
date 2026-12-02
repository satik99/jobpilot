export default function ScoreRing({ score }: { score: number }) {
    const r = 40;
    const circumference = 2 * Math.PI * r;
    const color = score >= 70 ? "stroke-emerald-500" : score >= 45 ? "stroke-amber-500" : "stroke-rose-500";

    return (
        <div className="relative h-24 w-24 shrink-0">
            <svg viewBox="0 0 100 100" className="h-full w-full -rotate-90">
                <circle cx="50" cy="50" r={r} fill="none" strokeWidth="10" className="stroke-slate-200" />
                <circle cx="50" cy="50" r={r} fill="none" strokeWidth="10" strokeLinecap="round"
                        className={`${color} transition-all duration-700`}
                        strokeDasharray={circumference}
                        strokeDashoffset={circumference * (1 - score / 100)} />
            </svg>
            <span className="absolute inset-0 flex items-center justify-center text-2xl font-semibold text-slate-900">
        {score}
      </span>
        </div>
    );
}