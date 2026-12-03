import type { VercelRequest, VercelResponse } from "@vercel/node";

export default async function handler(req: VercelRequest, res: VercelResponse) {
  res.setHeader("Access-Control-Allow-Origin", "*");
  if (req.method !== "GET") return res.status(405).json({ error: "Method not allowed" });
  const id = typeof req.query.id === "string" ? req.query.id : "";
  if (!/^[a-zA-Z0-9_-]{2,100}$/.test(id)) return res.status(400).json({ error: "Valid track id required" });

  const url = new URL(`https://api.audius.co/v1/tracks/${encodeURIComponent(id)}/stream`);
  url.searchParams.set("app_name", "GlassTone");
  try {
    const headers: Record<string, string> = {};
    if (process.env.AUDIUS_API_KEY) headers["x-api-key"] = process.env.AUDIUS_API_KEY;
    const upstream = await fetch(url, { method: "GET", headers, redirect: "manual", signal: AbortSignal.timeout(12000) });
    const location = upstream.headers.get("location");
    if (upstream.status >= 300 && upstream.status < 400 && location) {
      res.setHeader("Cache-Control", "private, max-age=60");
      return res.redirect(302, location);
    }
    if (upstream.ok) {
      res.setHeader("Content-Type", upstream.headers.get("content-type") || "audio/mpeg");
      return res.status(200).send(Buffer.from(await upstream.arrayBuffer()));
    }
    return res.status(502).json({ error: "This track is not streamable", providerStatus: upstream.status });
  } catch {
    return res.status(502).json({ error: "Streaming provider unavailable" });
  }
}
