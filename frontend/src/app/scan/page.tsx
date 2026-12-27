"use client";

import Link from "next/link";
import { FormEvent, useState } from "react";

type OcrResult = {
  detectedBrand: string;
  detectedName: string;
  detectedSku: string;
  detectedListPrice: number | null;
  detectedSalePrice: number | null;
  confidenceScore: number | null;
};

type ScanResponse = {
  scanId: string;
  status: string;
  ocr: OcrResult;
};

type Offer = {
  sourceCode: string;
  sourceName: string;
  sellerName: string;
  isOfficialStore: boolean;
  title: string;
  price: number;
  currency: string;
  priceCondition: string;
  matchScore: number;
  url: string;
};

type CompareResponse = {
  comparisonId: string;
  scanId: string;
  offlineEffectivePrice: number;
  bestOnlinePrice: number | null;
  priceDiffAmount: number | null;
  priceDiffPercent: number | null;
  verdict: string;
  verdictReason: string;
  sessionStatus?: string;
  comparedAt: string;
  offers: Offer[];
};

const API_BASE = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

function formatIdr(value: number | null) {
  if (value === null || Number.isNaN(value)) return "-";
  return new Intl.NumberFormat("id-ID", {
    style: "currency",
    currency: "IDR",
    maximumFractionDigits: 0,
  }).format(value);
}

export default function ScanPage() {
  const [file, setFile] = useState<File | null>(null);
  const [storeName, setStoreName] = useState("");
  const [scan, setScan] = useState<ScanResponse | null>(null);

  const [brand, setBrand] = useState("");
  const [productName, setProductName] = useState("");
  const [sku, setSku] = useState("");
  const [offlinePrice, setOfflinePrice] = useState("");
  const [prioritizeOfficial, setPrioritizeOfficial] = useState(true);

  const [comparison, setComparison] = useState<CompareResponse | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function handleUpload(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setComparison(null);

    if (!file) {
      setError("Pilih atau ambil foto label harga terlebih dahulu.");
      return;
    }

    setLoading(true);
    try {
      const formData = new FormData();
      formData.append("image", file);
      if (storeName.trim()) {
        formData.append("storeName", storeName.trim());
      }

      const res = await fetch(`${API_BASE}/api/v1/scans`, {
        method: "POST",
        body: formData,
      });
      if (!res.ok) {
        throw new Error(`Upload gagal (HTTP ${res.status})`);
      }

      const data = (await res.json()) as ScanResponse;
      setScan(data);
      setBrand(data.ocr.detectedBrand ?? "");
      setProductName(data.ocr.detectedName ?? "");
      setSku(data.ocr.detectedSku ?? "");
      const suggestedPrice = data.ocr.detectedSalePrice ?? data.ocr.detectedListPrice;
      setOfflinePrice(suggestedPrice ? String(suggestedPrice) : "");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Terjadi kesalahan saat upload.");
    } finally {
      setLoading(false);
    }
  }

  async function handleCompare(e: FormEvent) {
    e.preventDefault();
    if (!scan) return;
    setError(null);
    setLoading(true);

    try {
      const res = await fetch(`${API_BASE}/api/v1/scans/${scan.scanId}/compare`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          brand,
          productName,
          sku,
          offlinePrice: Number(offlinePrice),
          currency: "IDR",
          prioritizeOfficialStore: prioritizeOfficial,
        }),
      });
      if (!res.ok) {
        throw new Error(`Perbandingan gagal (HTTP ${res.status})`);
      }
      const data = (await res.json()) as CompareResponse;
      setComparison(data);
      if (data.sessionStatus) {
        setScan((prev) => (prev ? { ...prev, status: data.sessionStatus! } : prev));
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : "Terjadi kesalahan saat membandingkan.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="min-h-screen bg-zinc-950 text-zinc-100 p-4 sm:p-6">
      <div className="mx-auto max-w-xl space-y-6">
        <header className="flex items-center justify-between">
          <div>
            <p className="text-xs uppercase tracking-widest text-emerald-400">PriceSnap</p>
            <h1 className="text-xl font-semibold">Scan & Compare</h1>
          </div>
          <Link href="/" className="text-sm text-zinc-400 hover:text-zinc-200">
            Home
          </Link>
        </header>

        {error && (
          <div className="rounded-xl border border-red-500/40 bg-red-950/40 p-3 text-sm text-red-200">
            {error}
          </div>
        )}

        <form onSubmit={handleUpload} className="rounded-2xl border border-zinc-800 bg-zinc-900 p-5 space-y-4">
          <h2 className="font-medium">1. Foto / Upload Label Harga</h2>
          <input
            type="file"
            accept="image/jpeg,image/png,image/webp"
            capture="environment"
            onChange={(e) => setFile(e.target.files?.[0] ?? null)}
            className="block w-full text-sm text-zinc-300 file:mr-4 file:rounded-lg file:border-0 file:bg-zinc-800 file:px-3 file:py-2 file:text-sm file:text-zinc-100 hover:file:bg-zinc-700"
          />
          <input
            type="text"
            placeholder="Nama toko / mall (opsional)"
            value={storeName}
            onChange={(e) => setStoreName(e.target.value)}
            className="w-full rounded-xl border border-zinc-800 bg-zinc-950 px-3 py-2 text-sm"
          />
          <button
            type="submit"
            disabled={loading}
            className="w-full rounded-xl bg-emerald-500 hover:bg-emerald-400 disabled:opacity-50 text-zinc-950 font-semibold py-2.5 text-sm transition"
          >
            {loading ? "Memproses..." : "Upload & Baca Label"}
          </button>
        </form>

        {scan && (
          <form onSubmit={handleCompare} className="rounded-2xl border border-zinc-800 bg-zinc-900 p-5 space-y-4">
            <div className="flex items-center justify-between">
              <h2 className="font-medium">2. Konfirmasi Hasil OCR</h2>
              <span className="text-xs font-mono text-emerald-400">{scan.status}</span>
            </div>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              <input
                type="text"
                placeholder="Brand"
                value={brand}
                onChange={(e) => setBrand(e.target.value)}
                className="rounded-xl border border-zinc-800 bg-zinc-950 px-3 py-2 text-sm"
              />
              <input
                type="text"
                placeholder="SKU / Model"
                value={sku}
                onChange={(e) => setSku(e.target.value)}
                className="rounded-xl border border-zinc-800 bg-zinc-950 px-3 py-2 text-sm"
              />
            </div>
            <input
              type="text"
              placeholder="Nama produk"
              value={productName}
              onChange={(e) => setProductName(e.target.value)}
              className="w-full rounded-xl border border-zinc-800 bg-zinc-950 px-3 py-2 text-sm"
            />
            <input
              type="number"
              min={1}
              placeholder="Harga offline (IDR)"
              value={offlinePrice}
              onChange={(e) => setOfflinePrice(e.target.value)}
              className="w-full rounded-xl border border-zinc-800 bg-zinc-950 px-3 py-2 text-sm"
            />
            <label className="flex items-center gap-2 text-sm text-zinc-300">
              <input
                type="checkbox"
                checked={prioritizeOfficial}
                onChange={(e) => setPrioritizeOfficial(e.target.checked)}
              />
              Prioritaskan Official Store & kecocokan tinggi
            </label>
            <button
              type="submit"
              disabled={loading}
              className="w-full rounded-xl bg-zinc-100 hover:bg-white disabled:opacity-50 text-zinc-950 font-semibold py-2.5 text-sm transition"
            >
              {loading ? "Membandingkan..." : "Bandingkan Harga"}
            </button>
          </form>
        )}

        {comparison && (
          <section className="rounded-2xl border border-zinc-800 bg-zinc-900 p-5 space-y-4">
            <div className="flex items-center justify-between">
              <h2 className="font-medium">3. Hasil Perbandingan</h2>
              <span className="rounded-full bg-emerald-500/15 px-3 py-1 text-xs font-semibold text-emerald-300">
                {comparison.verdict}
              </span>
            </div>
            <p className="text-sm text-zinc-300">{comparison.verdictReason}</p>
            <div className="grid grid-cols-2 gap-3 text-sm">
              <div className="rounded-xl border border-zinc-800 bg-zinc-950 p-3">
                <p className="text-zinc-400">Harga Offline</p>
                <p className="font-semibold">{formatIdr(comparison.offlineEffectivePrice)}</p>
              </div>
              <div className="rounded-xl border border-zinc-800 bg-zinc-950 p-3">
                <p className="text-zinc-400">Online Terbaik</p>
                <p className="font-semibold text-emerald-400">{formatIdr(comparison.bestOnlinePrice)}</p>
              </div>
            </div>
            <div className="space-y-2">
              {comparison.offers.map((offer) => (
                <div
                  key={`${offer.sourceCode}-${offer.price}`}
                  className="flex items-center justify-between rounded-xl border border-zinc-800 bg-zinc-950 p-3 text-sm"
                >
                  <div>
                    <p className="font-medium">
                      {offer.sourceName}{" "}
                      {offer.isOfficialStore && (
                        <span className="ml-1 text-xs text-emerald-400">• Official</span>
                      )}
                    </p>
                    <p className="text-xs text-zinc-400">
                      {offer.title} (match {Math.round(offer.matchScore * 100)}%)
                    </p>
                  </div>
                  <p className="font-semibold">{formatIdr(offer.price)}</p>
                </div>
              ))}
            </div>
          </section>
        )}
      </div>
    </main>
  );
}
