/** 导出单词本检测（手册 1.2） */
const base = process.env.API_BASE || "http://localhost:8080";
const token = process.env.TOKEN || "";
const res = await fetch(`${base}/api/files/export/csv?userId=1&scope=all`, {
  headers: token ? { Authorization: `Bearer ${token}` } : {},
});
const contentType = res.headers.get("content-type") || "";
const ok =
  res.ok &&
  (contentType.includes("text/csv") ||
    contentType.includes("octet-stream") ||
    contentType.includes("application/csv"));
console.log(JSON.stringify({ ok, status: res.status, contentType }, null, 2));
process.exit(ok ? 0 : 1);
