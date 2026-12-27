"use client";

import { useEffect, useState } from "react";

type HealthState = {
  status: string;
  service: string;
  timestamp: string;
};

const API_BASE = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

export function BackendHealthCard() {
  const [health, setHealth] = useState<HealthState>({
    status: "CHECKING",
    service: "pricesnap-backend",
    timestamp: "-",
  });

  useEffect(() => {
    let active = true;
    fetch(`${API_BASE}/api/health`, { cache: "no-store" })
      .then(async (res) => {
        if (!res.ok) {
          throw new Error(`HTTP ${res.status}`);
        }
        return (await res.json()) as HealthState;
      })
      .then((data) => {
        if (active) setHealth(data);
      })
      .catch(() => {
        if (active) {
          setHealth({
            status: "DOWN",
            service: "pricesnap-backend",
            timestamp: "unreachable",
          });
        }
      });
    return () => {
      active = false;
    };
  }, []);

  return (
    <div className="rounded-xl border border-zinc-800 bg-zinc-950 p-4 text-sm space-y-1">
      <p><span className="text-zinc-400">Backend:</span> {health.service}</p>
      <p>
        <span className="text-zinc-400">Status:</span>{" "}
        <span className="font-mono text-emerald-400">{health.status}</span>
      </p>
      <p>
        <span className="text-zinc-400">Timestamp:</span>{" "}
        <span className="font-mono text-xs">{health.timestamp}</span>
      </p>
    </div>
  );
}
