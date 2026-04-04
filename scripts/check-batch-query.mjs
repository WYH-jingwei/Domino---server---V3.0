/**
 * 批量查询检测（手册 1.1）
 * Node 18+ 内置 fetch
 */
const base = process.env.API_BASE || "http://localhost:8080";
const token = process.env.TOKEN || "";
const payload = { text: "apple\nbanana\npronunciation" };

const res = await fetch(`${base}/queries`, {
  method: "POST",
  headers: {
    "Content-Type": "application/json",
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
  },
  body: JSON.stringify(payload),
});

const ok = res.ok;
const body = await res.json().catch(() => ({}));
const hasList = Array.isArray(body?.results) || Array.isArray(body?.data);
console.log(JSON.stringify({ ok, hasList, status: res.status }, null, 2));
process.exit(ok && hasList ? 0 : 1);
