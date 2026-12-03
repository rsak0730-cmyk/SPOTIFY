import type { VercelRequest, VercelResponse } from "@vercel/node";

const API = "https://api.audius.co/v1";

export default async function handler(req: VercelRequest, res: VercelResponse) {
  res.setHeader("Access-Control-Allow-Origin", "*");
  res.setHeader("Access-Control-Allow-Methods", "GET, OPTIONS");
  res.setHeader("Access-Control-Allow-Headers", "Content-Type");
  res.setHeader("Cache-Control", "s-maxage=60, stale-while-revalidate=300");
  if (req.method === "OPTIONS") return res.status(204).end();
  if (req.method !== "GET") return res.status(405).json({ error: "Method not allowed" });

  const query = typeof req.query.q === "string" ? req.query.q.trim().slice(0, 120) : "";
  const kind = typeof req.query.kind === "string" ? req.query.kind : "trending";
  const limit = Math.min(30, Math.max(1, Number(req.query.limit) || 20));
  const offset = Math.max(0, Number(req.query.offset) || 0);
  if (kind === "search" && !query) return res.status(400).json({ error: "q is required for search" });

  const path = kind === "search" ? "/tracks/search" : kind === "latest" ? "/tracks/latest" : "/tracks/trending";
  const url = new URL(API + path);
  if (query) url.searchParams.set("query", query);
  url.searchParams.set("limit", String(limit));
  url.searchParams.set("offset", String(offset));

  try {
    const headers: Record<string, string> = { Accept: "application/json" };
    if (process.env.AUDIUS_API_KEY) headers["x-api-key"] = process.env.AUDIUS_API_KEY;
    const upstream = await fetch(url, { headers, signal: AbortSignal.timeout(12000) });
    if (!upstream.ok) return res.status(502).json({ error: "Music provider unavailable", providerStatus: upstream.status });
    const payload = await upstream.json();
    return res.status(200).json({ provider: "audius", data: payload.data ?? [], offset, limit });
  } catch {
    return res.status(502).json({ error: "Could not reach music provider" });
  }
}
