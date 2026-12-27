async function getBackendHealth() {
  const baseUrl = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";
  try {
    const res = await fetch(`${baseUrl}/api/health`, { cache: "no-store" });
    if (!res.ok) {
      return { status: "ERROR", service: "pricesnap-backend", timestamp: `HTTP ${res.status}` };
    }
    return (await res.json()) as { status: string; service: string; timestamp: string };
  } catch {
    return { status: "DOWN", service: "pricesnap-backend", timestamp: "unreachable" };
  }
}

export default async function HomePage() {
  const health = await getBackendHealth();

  return (
    <main className="min-h-screen bg-zinc-950 text-zinc-100 flex flex-col items-center justify-center p-6">
      <div className="w-full max-w-md rounded-2xl border border-zinc-800 bg-zinc-900 p-6 space-y-4">
        <div className="space-y-1">
          <p className="text-xs uppercase tracking-widest text-emerald-400">PriceSnap MVP</p>
          <h1 className="text-2xl font-semibold">Scan it. Compare it. Shop smarter.</h1>
        </div>
        <div className="rounded-xl border border-zinc-800 bg-zinc-950 p-4 text-sm space-y-1">
          <p><span className="text-zinc-400">Backend:</span> {health.service}</p>
          <p><span className="text-zinc-400">Status:</span> <span className="font-mono text-emerald-400">{health.status}</span></p>
          <p><span className="text-zinc-400">Timestamp:</span> <span className="font-mono text-xs">{health.timestamp}</span></p>
        </div>
      </div>
    </main>
  );
}
