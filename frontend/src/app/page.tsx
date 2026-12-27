import Link from "next/link";
import { BackendHealthCard } from "@/components/BackendHealthCard";

export default function HomePage() {
  return (
    <main className="min-h-screen bg-zinc-950 text-zinc-100 flex flex-col items-center justify-center p-6">
      <div className="w-full max-w-md rounded-2xl border border-zinc-800 bg-zinc-900 p-6 space-y-5">
        <div className="space-y-1">
          <p className="text-xs uppercase tracking-widest text-emerald-400">PriceSnap MVP</p>
          <h1 className="text-2xl font-semibold">Scan it. Compare it. Shop smarter.</h1>
          <p className="text-sm text-zinc-400">
            Bandingkan harga label diskon di toko offline dengan penawaran online Indonesia.
          </p>
        </div>

        <Link
          href="/scan"
          className="block w-full text-center rounded-xl bg-emerald-500 hover:bg-emerald-400 text-zinc-950 font-semibold py-3 transition"
        >
          Scan Price
        </Link>

        <BackendHealthCard />
      </div>
    </main>
  );
}
