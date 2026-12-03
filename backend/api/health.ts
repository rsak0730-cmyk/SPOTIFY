import type { VercelRequest, VercelResponse } from "@vercel/node";

export default function handler(_req: VercelRequest, res: VercelResponse) {
  res.setHeader("Cache-Control", "no-store");
  return res.status(200).json({
    service: "GlassTone Streaming API",
    status: "ok",
    provider: "Audius",
    mode: "online-only",
    timestamp: new Date().toISOString()
  });
}
